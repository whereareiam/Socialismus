#!/usr/bin/env bash
# Deletes caches of a ref, so that GitHub, which keeps 10 GB for the whole repository, does not drop one in use instead.
#
#   forget-caches.sh <ref>                     every cache of the ref
#   forget-caches.sh <ref> run <key>           the Gradle caches of one journeys run, whose key holds <key>
#   forget-caches.sh <ref> superseded <sha>    the Gradle caches of journeys runs of any other commit
set -euo pipefail

ref="$1"
which="${2:-all}"
export VALUE="${3:-}"

case "$which" in
	all) filter='true' ;;
	run) filter='(.key | contains("[" + env.VALUE + "]"))' ;;
	superseded) filter='(.key | test("\\|journeys\\[run-[0-9]+\\]-")) and (.key | endswith("-" + env.VALUE) | not)' ;;
	*) echo "::error::Unknown caches '$which'" >&2; exit 1 ;;
esac
[[ "$which" == all || -n "$VALUE" ]] || { echo "::error::'$which' needs a value" >&2; exit 1; }

gh cache list --ref "$ref" --limit 1000 --json id,key --jq ".[] | select($filter) | \"\(.id) \(.key)\"" |
	while read -r id key; do
		echo "$key"
		# Another run may have deleted it in the meantime.
		[[ -n "${DRY_RUN:-}" ]] || gh cache delete "$id" < /dev/null || echo "::notice::$key was not deleted"
	done

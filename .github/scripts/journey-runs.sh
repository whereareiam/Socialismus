#!/usr/bin/env bash
# Prints the journey runs of a selection as a matrix for GitHub Actions: one job per suite, platform and version, or
# two where the servers are slow.
#
#   journey-runs.sh checks                         every suite each platform checks, at the newest version
#   journey-runs.sh compatibility                  the compatibility journeys at every older version
#   journey-runs.sh select <suites> <platforms> <versions>
#
# Each argument of select is a list such as chat,commands or paper,neoforge, or all; a version may be newest. With all
# suites, a version older than the newest runs the compatibility journeys, the ones whose outcome depends on it.
# Two jobs share the compatibility journeys at the versions older than a platform's splitBefore, whose servers are slow.
# socialismus-testing/src/anvil/resources/servers.json names the platforms, their suites and their versions.
set -euo pipefail

servers="$(dirname "$0")/../../socialismus-testing/src/anvil/resources/servers.json"

case "${1:-}" in
  checks) suites=checks platforms=all versions=newest ;;
  compatibility) suites=compatibility platforms=all versions=older ;;
  select) suites="${2:?suites}" platforms="${3:?platforms}" versions="${4:?versions}" ;;
  *) echo "usage: $0 checks | compatibility | select <suites> <platforms> <versions>" >&2; exit 2 ;;
esac

jq --compact-output --exit-status \
  --arg suites "$suites" --arg platforms "$platforms" --arg versions "$versions" '
  def list: split(",") | map(gsub("^\\s+|\\s+$"; "")) | map(select(. != ""));
  def numbers: split(".") | map(tonumber);
  def known($what; $names): map(if IN($names[]) then . else error("no \($what) \(.); known: \($names | join(", "))") end);

  . as $servers
  | .minecraft as $newest
  | ([.platforms[].suites[]] | unique) as $allSuites
  | ([.platforms[].builds | keys[]] | unique) as $allVersions
  | (if $platforms == "all" then .platforms | keys else $platforms | list | known("platform"; $servers.platforms | keys) end) as $on
  | (if $suites | IN("all", "checks", "compatibility") then [$suites]
     else $suites | list | known("suite"; $allSuites + ["compatibility"]) end) as $asked
  | (if $versions == "all" then $allVersions
     elif $versions == "older" then $allVersions - [$newest]
     else $versions | list | map(if . == "newest" then $newest else . end) | known("version"; $allVersions) end) as $at

  | [ $on[] as $platform
      | $servers.platforms[$platform] as $runs
      | $at[] as $minecraft
      | select($runs.builds | has($minecraft))
      | $asked[]
      | (if . == "all" then (if $minecraft == $newest then $runs.suites[] else "compatibility" end)
         elif . == "checks" then ($runs.checks // $runs.suites)[]
         else . end) as $suite
      | select($suite == "compatibility" or ($runs.suites | index($suite)))
      | (if $suite == "compatibility" and $runs.splitBefore and ($minecraft | numbers) < ($runs.splitBefore | numbers)
         then 2 else 1 end) as $parts
      | range(1; $parts + 1) as $part
      | {name: ("\($suite) · \($platform) \($minecraft)" + if $parts > 1 then " · \($part)/\($parts)" else "" end),
         $suite, $platform, $minecraft, velocity: $servers.velocity.newest, $part, $parts} ]

  # An older Velocity runs in front of the newest Minecraft version it speaks.
  + [ $servers.velocity.minecraft | to_entries[]
      | select(($on | index("paper")) and ($asked | any(IN("all", "compatibility"))) and (.value | IN($at[])))
      | {name: "compatibility · velocity \(.key)", suite: "compatibility", platform: "paper", minecraft: .value, velocity: .key,
         part: 1, parts: 1} ]

  | if length == 0 then error("no journey runs on this selection")
    elif length > 256 then error("\(length) runs are more than the 256 jobs of a matrix; select fewer")
    else {include: .} end
' "$servers"

// A module whose default texts name what a word is, <name> or <bad>, instead of a colour. The build fails on any other
// tag and where two coloured words touch.
tasks.named<JavaCompile>("compileJava") {
    options.compilerArgs.add("-Asemantica.styled=true")
}

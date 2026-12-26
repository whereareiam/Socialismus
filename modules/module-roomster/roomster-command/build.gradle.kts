plugins {
    id("module-java")
}

dependencies {
    compileOnly(libs.commandant)
    compileOnly(libs.cloud.annotations)
    compileOnly(projects.moduleRoomsterApi)
    compileOnly(projects.moduleRoomsterCommon)
    testImplementation(projects.moduleRoomsterApi)
    testImplementation(projects.moduleRoomsterCommon)
    testImplementation(libs.commandant)
    testImplementation(libs.cloud.annotations)
}

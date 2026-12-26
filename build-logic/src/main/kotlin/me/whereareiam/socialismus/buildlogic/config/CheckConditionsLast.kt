package me.whereareiam.socialismus.buildlogic.config

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.FieldVisitor
import org.objectweb.asm.Opcodes

/**
 * Fails when a config class has a field after its lists of conditions. The order of the fields is the order of the keys
 * in the files Socialismus writes, where conditions such as `requires` and `reaches` come last.
 */
@CacheableTask
abstract class CheckConditionsLast : DefaultTask() {
    @get:Classpath
    abstract val classes: ConfigurableFileCollection

    @get:OutputFile
    abstract val report: RegularFileProperty

    init {
        group = "verification"
        description = "Checks that conditions are the last fields of the config classes."
    }

    @TaskAction
    fun check() {
        val misplaced = classes.asFileTree.matching { include("**/*.class") }.files.sorted().flatMap { file ->
            val fields = Fields().also { ClassReader(file.readBytes()).accept(it, ClassReader.SKIP_CODE) }
            fields.afterConditions().map { "${fields.type}.$it" }
        }
        if (misplaced.isNotEmpty())
            throw GradleException("Conditions come last in a config, but these fields follow them: ${misplaced.joinToString()}")

        report.get().asFile.writeText("Conditions come last.\n")
    }

    private class Fields : ClassVisitor(Opcodes.ASM9) {
        var type = ""
        private val fields = mutableListOf<Pair<String, Boolean>>()

        fun afterConditions(): List<String> = fields.dropWhile { !it.second }.filter { !it.second }.map { it.first }

        override fun visit(version: Int, access: Int, name: String, signature: String?, superName: String?, interfaces: Array<out String>?) {
            type = name.substringAfterLast('/').replace('$', '.')
        }

        override fun visitField(access: Int, name: String, descriptor: String, signature: String?, value: Any?): FieldVisitor? {
            // Lombok's builders keep defaults in fields such as swaps$value.
            if (access and (Opcodes.ACC_STATIC or Opcodes.ACC_SYNTHETIC) == 0 && '$' !in name)
                fields += name to (descriptor == CONDITIONS)
            return null
        }
    }

    private companion object {
        const val CONDITIONS = "Lme/whereareiam/conditia/model/Requirements;"
    }
}

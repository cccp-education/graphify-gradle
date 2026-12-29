package graphify

import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import java.io.File
import javax.inject.Inject

public open class GraphifyExtension
    @Inject
    constructor(
        objects: ObjectFactory,
    ) {
        public val rootDir: Property<File> = objects.property(File::class.java)
        public val outputFile: Property<File> = objects.property(File::class.java)
        public val excludePatterns: ListProperty<String> = objects.listProperty(String::class.java)
        public val dagLevels: MapProperty<String, Int> = objects.mapProperty(String::class.java, Int::class.java)
        public val foundryDir: Property<File> = objects.property(File::class.java)
        public val incremental: Property<Boolean> = objects.property(Boolean::class.java)
        public val cacheFile: Property<File> = objects.property(File::class.java)

        init {
            incremental.convention(false)
            excludePatterns.convention(
                listOf(
                    "**/build/**",
                    "**/node_modules/**",
                    "**/.gradle/**",
                    "**/.git/**",
                    "**/.idea/**",
                    "**/target/**",
                ),
            )
        }
    }

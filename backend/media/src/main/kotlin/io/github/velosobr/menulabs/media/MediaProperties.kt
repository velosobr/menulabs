package io.github.velosobr.menulabs.media

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.nio.file.Path

@ConfigurationProperties("menulabs.media")
class MediaProperties(val directory: String = "")

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(MediaProperties::class)
class MediaConfig {

    @Bean
    fun imageFiles(properties: MediaProperties): ImageFiles {
        check(properties.directory.isNotBlank()) { "The images need a folder that is kept between restarts. Set MENULABS_MEDIA_DIRECTORY." }
        return FolderImageFiles(Path.of(properties.directory))
    }
}

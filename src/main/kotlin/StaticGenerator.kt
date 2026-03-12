package com.mthryan

import com.mthryan.domain.WebSite
import java.io.File

class StaticGenerator(val inputFolder: File, val outputRootFolder: File) {
    fun generate(webSite: WebSite) {
        outputRootFolder.mkdirs()

        val outputName = webSite::class.simpleName!!
        val outputFolder = File(outputRootFolder, outputName)
        outputFolder.mkdirs()

        if (outputFolder.exists()) {
            outputFolder.deleteRecursively()
        }
        outputFolder.mkdirs()

        val siteFolder = File(outputFolder, "site")
        siteFolder.mkdirs()
        webSite.generate(inputFolder, siteFolder)

        val version = System.currentTimeMillis()
        val imageTag = "${outputName.lowercase()}:${version}"

        generateNginxFile(outputFolder)
        generateDockerFile(outputFolder)
        generateBuildScripts(imageTag, outputFolder)
        generateRunScripts(imageTag, outputFolder)
    }

    fun generateNginxFile(outRoot: File) {
        val content = $$"""
        worker_processes auto;

        events {
            worker_connections 1024;
        }

        http {
            include       mime.types;
            default_type  application/octet-stream;

            sendfile on;
            tcp_nopush on;
            tcp_nodelay on;

            keepalive_timeout 65;

            server {
                listen 80;
                server_name _;

                root /var/www/site;
                index index.html;

                location / {
                    try_files $uri $uri/ /index.html;
                }
            }
        }
        """.trimIndent()

        File(outRoot, "nginx.conf").writeText(content)
    }

    fun generateDockerFile(outRoot: File) {
        val content = """
        FROM nginx:alpine

        # remove config default
        RUN rm /etc/nginx/conf.d/default.conf

        # copia config principal
        COPY nginx.conf /etc/nginx/nginx.conf

        # copia site
        COPY site/ /var/www/site/

        EXPOSE 80

        CMD ["nginx", "-g", "daemon off;"]
        """.trimIndent()

        File(outRoot, "Dockerfile").writeText(content)
    }

    fun generateBuildScripts(imageTag: String, outFolder: File) {
        val content = "docker build -t $imageTag -f Dockerfile ."

        File(outFolder, "docker-build.sh").writeText(content)
        File(outFolder, "docker-build.ps1").writeText(content)
    }

    fun generateRunScripts(imageTag: String, outFolder: File) {
        val content = "docker run -p 8080:80 $imageTag"

        File(outFolder, "docker-run.sh").writeText(content)
        File(outFolder, "docker-run.ps1").writeText(content)
    }
}
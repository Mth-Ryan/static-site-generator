data class PostMetadata(
    val title: String,
    val subtitle: String,
    val thumbUrl: String,
    val authorName: String,
    val authorEmail: String,
    val authorAvatarUrl: String,
    val tags: List<String>,
    val createdAt: String,
    val updatedAt: String?)

data class Post(
    val file: File,
    val metadata: PostMetadata,
    val document: MarkdownDocument)

class ExampleBlog : WebSite() {
    override fun generate(inputFolder: File, outputFolder: File) {
        inputFolder.child("public").copyRecursively(outputFolder.child("public"))

        // Posts pages
        val posts = inputFolder.child("posts").listFilesWithExtension(".md").map {
            val document = parseMarkdown(it.readText())
            val metadata = document.getMetadata()
            Post(it, parseMetadata(it, metadata), document)
        }.sortedByDescending  { it.metadata.createdAt ?: "" }.toList()

        val postsFolder = outputFolder.child("posts")
        postsFolder.mkdirs()

        posts.forEach {
            postsFolder.child("${it.file.nameWithoutExtension}.html").writePage {
                postsTemplate(it.metadata, it.document)
            }
        }

        // Paginated posts lists
        val postsListFolder = postsFolder.child("list")
        postsListFolder.mkdirs()

        val postsListChunked = posts.chunked(10)
        for ((index, posts) in postsListChunked.withIndex()) {
            val page = index + 1
            val isLast = page == postsListChunked.size

            postsListFolder.child("${page}.html").writePage {
                postsList(page, posts, isLast)
            }
        }

        // Home and about pages
        outputFolder.child("index.html").writePage {
            home(posts.take(6))
        }

        outputFolder.child("about-me.html").writePage {
            aboutMe()
        }
    }

    fun HTML.home(posts: List<Post>) {
        head {
            title { +"My blog" }
            link(rel = "stylesheet", href = "/public/styles/app.css")
        }

        body {
            blogHeader()

            main {
                ul {
                    posts.forEach { post ->
                        li { 
                            a {
                                href = "/posts/${post.file.nameWithoutExtension}.html"
                                span { +post.metadata.title }
                                span { 
                                    +" - " 
                                    +post.metadata.createdAt 
                                }
                            }
                        }
                    }
                }

                a {
                    href = "/posts/list/1.html"
                    +"See all posts"
                }
            }
        }
    }

    fun HTML.aboutMe() {
        head {
            title { +"About Me - My blog" }
        }

        body {
            main {
                h1 { +"About Me" }
                p { +"Nothing to say really" }
            }
        }
    }

    fun HTML.postsTemplate(metadata: PostMetadata, document: MarkdownDocument) {
        head {
            title { +"${metadata.title} - My blog" }
            link(rel = "stylesheet", href = "/public/styles/app.css")
            link(rel = "stylesheet", href = "/public/styles/prism.css")
            script {
                src = "/public/scripts/prism.js"
                defer = true
            }
        }

        body {
            blogHeader()

            main {
                img { 
                    src = metadata.thumbUrl 
                }

                hGroup {
                    h1 { +metadata.title }
                    h2 { +metadata.subtitle }
                }

                ul(classes = "tags") {
                    metadata.tags.forEach { tag ->
                        li { +tag }
                    }
                }

                renderMarkdown(document)
            }
        }
    }

    fun HTML.postsList(page: Int, posts: List<Post>, isLast: Boolean) {
        head {
            title { +"Posts: page ${page} - My blog" }
            link(rel = "stylesheet", href = "/public/styles/app.css")
        }

        body {
            blogHeader()

            main {                
                h1 { +"Posts list - page: ${page}" }

                ul {
                    posts.forEach { post ->
                        li { 
                            a {
                                href = "/posts/${post.file.nameWithoutExtension}.html"
                                span { +post.metadata.title }
                                span { 
                                    +" - " 
                                    +post.metadata.createdAt 
                                }
                            }
                        }
                    }
                }

                if (page != 1) {
                    a {
                        href = "/posts/list/${page - 1}.html"
                        +"Previous page"
                    }
                }

                if (!isLast) {
                    a {
                        href = "/posts/list/${page + 1}.html"
                        +"Next Page"
                    }   
                }
            }
        }    
    }

    fun BODY.blogHeader() {
        header {
            div {
                a {
                    href = "/"
                    h1 { +"My Blog" }
                }
            }
        }
    }

    fun parseMetadata(f: File, m: MarkdownMetadata) = PostMetadata(
        m["title"] ?: error("title no found on ${f.absolutePath}"),
        m["subtitle"] ?: error("subtitle no found on ${f.absolutePath}"),
        m["thumbUrl"] ?: error("thumbUrl no found on ${f.absolutePath}"),
        m["authorName"] ?: error("authorName no found on ${f.absolutePath}"),
        m["authorEmail"] ?: error("authorEmail no found on ${f.absolutePath}"),
        m["authorAvatarUrl"] ?: error("authorAvatarUrl no found on ${f.absolutePath}"),
        m.getList("tags"),
        m["createdAt"] ?: error("createdAt no found on ${f.absolutePath}"),
        m["updatedAt"])
}

ExampleBlog()
---
title: First Post
subtitle: My first post on this blog
thumbUrl: /public/images/thumbs/first-post.png
authorName: Mateus Ryan
authorEmail: mthryan@protonmail.com
authorAvatarUrl: https://avatars.githubusercontent.com/u/46976272?v=4
tags:
  - Greetings
  - Tech
createdAt: 2026-03-12 18:47
---

Creating a blog is really simple, you just need a static site generator
that transforms markdown in html with some templates. And a good web
server like nginx.

```kotlin
fun myPageTemplate(htmlFile: File, meta: Metadata, content: List<MarkdownElement>) {
    renderPage(htmlFile) {
        head {
            title { +"${meta.title} - Your Blog" }
        }
        
        body {
            header {
                h1 { +"Your Blog" }
            }
            
            main {
                h1 { +meta.title }
                h2 { +meta.subtitle }
                
                ul {
                    for (tag in meta.tags) {
                        li { +tag }
                    }
                }
                
                article {
                    renderMarkdownContent(content)
                }
                
                aside {
                    renderMarkdownSummary(content)
                }
            }
        }
    }
}
```

Call your generator: `generator example-blog -o out`

Then serve: 
```
cp -r out/* /www
systemctl restart nginx
```
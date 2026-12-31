package io.github.velosobr.menulabs.shared

private const val PLATFORM_NAME = "menulabs"

private val storefrontRoutes = setOf("actuator", "api", "assets", "error", "images", "webjars")

private val platformWords = setOf(
    "about", "account", "admin", "ajuda", "app", "atendimento", "auth", "blog", "cadastro", "conta", "contato", "dashboard", "docs",
    "entrar", "health", "help", "login", "loja", "lojas", "logout", "painel", "pedido", "pedidos", "pix", "planos", "privacidade",
    "privacy", "public", "robots", "sair", "sitemap", "sobre", "static", "status", "store", "stores", "suporte", "support", "termos",
    "terms", "well-known", "www",
)

public fun isReservedStoreSlug(slug: String): Boolean =
    slug in storefrontRoutes || slug in platformWords || slug.startsWith(PLATFORM_NAME)

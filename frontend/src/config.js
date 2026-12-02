// Ana sayfa (Thymeleaf). Geliştirmede .env.development'tan gelir (Spring Boot ayrı portta);
// yayında React ve ana sayfa aynı sunucuda olacağı için "/" yeterli
export const HOME_URL = import.meta.env.VITE_HOME_URL ?? '/'

export const LOGIN_URL = `${HOME_URL}login`
export const LOGOUT_URL = `${HOME_URL}logout`

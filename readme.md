App Startup
↓
Spring scans @Bean SecurityFilterChain
↓
Spring injects it into FilterChainProxy
↓
Spring registers FilterChainProxy as a Servlet Filter
↓
Tomcat starts

Client HTTP Request
↓
Tomcat
↓
FilterChainProxy
↓
JwtAuthenticationFilter
↓
AuthorizationFilter
↓
DispatcherServlet
↓
Controller
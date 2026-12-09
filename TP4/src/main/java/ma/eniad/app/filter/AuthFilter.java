package ma.eniad.app.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

// TP 4 : /ventes ajouté (vente en POST et historique en GET)
@WebFilter(urlPatterns = {"/dashboard", "/produits", "/produits/*", "/ventes"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        if (session != null && session.getAttribute("user") != null) {
            chain.doFilter(request, response);       // connecté : on laisse passer
            return;
        }

        // Non connecté : on retient la page demandée (bonus) puis on envoie vers /login
        if (req.getMethod().equalsIgnoreCase("GET")) {
            String cible = req.getRequestURI();
            if (req.getQueryString() != null) {
                cible = cible + "?" + req.getQueryString();
            }
            req.getSession(true).setAttribute("pageDemandee", cible);
        }
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}

package ma.eniad.app.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URI;

/** Bonus : inverse le thème (cookie "theme") et revient sur la page d'origine. */
@WebServlet("/theme")
public class ThemeServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String actuel = "light";
        if (req.getCookies() != null) {
            for (Cookie c : req.getCookies()) {
                if ("theme".equals(c.getName())) {
                    actuel = c.getValue();
                }
            }
        }

        Cookie nouveau = new Cookie("theme", "dark".equals(actuel) ? "light" : "dark");
        nouveau.setMaxAge(60 * 60 * 24 * 30);
        nouveau.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        resp.addCookie(nouveau);

        resp.sendRedirect(retour(req));
    }

    private String retour(HttpServletRequest req) {
        String accueil = req.getContextPath() + "/dashboard";
        String referer = req.getHeader("Referer");
        try {
            URI uri = new URI(referer);
            String chemin = uri.getRawPath();
            if (chemin != null && chemin.startsWith(req.getContextPath() + "/") && !chemin.startsWith("//")) {
                return uri.getRawQuery() == null ? chemin : chemin + "?" + uri.getRawQuery();
            }
        } catch (Exception ignore) {
            // pas de Referer ou adresse invalide
        }
        return accueil;
    }
}

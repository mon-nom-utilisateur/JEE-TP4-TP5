package ma.eniad.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String LOGIN_ATTENDU = "admin";
    private static final String MOT_DE_PASSE_ATTENDU = "password";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        afficher(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String login = req.getParameter("username");
        String motDePasse = req.getParameter("password");

        boolean ok = LOGIN_ATTENDU.equals(login) && MOT_DE_PASSE_ATTENDU.equals(motDePasse);

        if (!ok) {
            // Échec : forward (même requête) pour garder le message et le login saisi
            req.setAttribute("erreur", "Identifiants invalides, réessayez.");
            req.setAttribute("loginSaisi", login);
            afficher(req, resp);
            return;
        }

        // Succès : redirect (nouvelle requête GET)
        HttpSession session = req.getSession();
        session.setAttribute("user", login);

        String destination = (String) session.getAttribute("pageDemandee");
        session.removeAttribute("pageDemandee");
        resp.sendRedirect(destination != null ? destination : req.getContextPath() + "/dashboard");
    }

    private void afficher(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }
}

package ma.eniad.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.listener.AppInitListener;
import ma.eniad.app.model.Produit;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        req.setAttribute("user", session.getAttribute("user"));

        // TP 4 : les statistiques sont calculées à partir de l'interface (trouverTous)
        ProduitDao dao = (ProduitDao) getServletContext().getAttribute(AppInitListener.PRODUIT_DAO);
        List<Produit> produits = dao.trouverTous();

        BigDecimal valeur = BigDecimal.ZERO;
        int ruptures = 0;
        for (Produit p : produits) {
            valeur = valeur.add(p.getPrix().multiply(BigDecimal.valueOf(p.getStock())));
            if (p.isEnRupture()) {
                ruptures++;
            }
        }

        req.setAttribute("nbProduits", produits.size());
        req.setAttribute("nbRuptures", ruptures);
        req.setAttribute("valeurStock", valeur);

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}

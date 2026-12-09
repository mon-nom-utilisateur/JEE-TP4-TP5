package ma.eniad.app.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import ma.eniad.app.model.Produit;
import ma.eniad.app.service.CatalogueService;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @EJB
    private CatalogueService catalogue;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        req.setAttribute("user", session.getAttribute("user"));

        List<Produit> produits = catalogue.lister(null, null);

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

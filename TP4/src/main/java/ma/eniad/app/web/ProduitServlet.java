package ma.eniad.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Optional;
import ma.eniad.app.dao.ContrainteException;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.listener.AppInitListener;
import ma.eniad.app.model.Produit;
import ma.eniad.app.model.ProduitValidator;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private static final String LISTE = "/WEB-INF/views/produits/list.jsp";
    private static final String FORMULAIRE = "/WEB-INF/views/produits/form.jsp";

    private ProduitDao dao;     // TP 4 : l'interface, plus la classe concrète

    @Override
    public void init() {
        dao = (ProduitDao) getServletContext().getAttribute(AppInitListener.PRODUIT_DAO);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "new":
                ouvrirFormulaire(req, resp, new Produit());
                break;
            case "edit":
                Optional<Produit> existant = chercher(req.getParameter("id"));
                if (existant.isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Ce produit n'existe pas.");
                } else {
                    ouvrirFormulaire(req, resp, existant.get());
                }
                break;
            default:
                req.setAttribute("produits", dao.rechercher(req.getParameter("q"), req.getParameter("tri")));
                req.getRequestDispatcher(LISTE).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        if ("delete".equals(req.getParameter("action"))) {
            supprimer(req);
        } else if (!enregistrer(req, resp)) {
            return;   // formulaire ré-affiché (forward) ou erreur 404 déjà envoyée
        }

        // Pattern PRG : après un POST réussi, on redirige vers la liste
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    private void supprimer(HttpServletRequest req) {
        Optional<Produit> p = chercher(req.getParameter("id"));
        if (p.isEmpty()) {
            return;
        }
        try {
            dao.supprimer(p.get().getId());
            Flash.succes(req, "Le produit « " + p.get().getNom() + " » a été supprimé.");
        } catch (ContrainteException e) {
            // Clé étrangère : le produit apparaît dans la table vente
            Flash.erreur(req, "Impossible de supprimer « " + p.get().getNom()
                    + " » : ce produit a déjà été vendu.");
        }
    }

    /** @return true si le produit a été enregistré, false sinon. */
    private boolean enregistrer(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long id = null;
        String idTexte = req.getParameter("id");
        if (idTexte != null && !idTexte.isBlank()) {
            Optional<Produit> existant = chercher(idTexte);
            if (existant.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Ce produit n'existe pas.");
                return false;
            }
            id = existant.get().getId();
        }

        ProduitValidator validation = new ProduitValidator(id,
                req.getParameter("nom"), req.getParameter("description"),
                req.getParameter("prix"), req.getParameter("stock"));

        if (!validation.estValide()) {
            req.setAttribute("erreurs", validation.getErreurs());
            ouvrirFormulaire(req, resp, validation.getProduit());
            return false;
        }

        Produit produit = validation.getProduit();
        if (id == null) {
            dao.creer(produit);
            Flash.succes(req, "Le produit « " + produit.getNom() + " » a été créé (n° " + produit.getId() + ").");
        } else {
            dao.modifier(produit);
            Flash.succes(req, "Le produit « " + produit.getNom() + " » a été mis à jour.");
        }
        return true;
    }

    private void ouvrirFormulaire(HttpServletRequest req, HttpServletResponse resp, Produit p)
            throws ServletException, IOException {
        req.setAttribute("produit", p);
        req.getRequestDispatcher(FORMULAIRE).forward(req, resp);
    }

    private Optional<Produit> chercher(String idTexte) {
        Long id = Flash.convertirLong(idTexte);
        return id == null ? Optional.empty() : dao.trouverParId(id);
    }
}

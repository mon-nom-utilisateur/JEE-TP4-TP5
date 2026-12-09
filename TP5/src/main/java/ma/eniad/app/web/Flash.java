package ma.eniad.app.web;

import jakarta.servlet.http.HttpServletRequest;

/** Petits utilitaires partagés par les contrôleurs : messages flash et conversion des paramètres. */
final class Flash {

    private Flash() {
    }

    /** Message vert affiché une seule fois sur la page suivante. */
    static void succes(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flash", message);
    }

    /** Message rouge affiché une seule fois sur la page suivante. */
    static void erreur(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashErreur", message);
    }

    static Long convertirLong(String valeur) {
        if (valeur == null) {
            return null;
        }
        try {
            return Long.parseLong(valeur.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** @return la quantité si c'est un entier entre 1 et max, sinon null. */
    static Integer convertirQuantite(String valeur, int max) {
        Long q = convertirLong(valeur);
        return q == null || q < 1 || q > max ? null : q.intValue();
    }
}

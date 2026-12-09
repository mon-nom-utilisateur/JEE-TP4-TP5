package ma.eniad.app.service;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;
import java.util.logging.Level;
import java.util.logging.Logger;
import ma.eniad.app.dao.DonneesException;
import ma.eniad.app.dao.AuditDao;

/**
 * Bonus : journal d'audit.
 * REQUIRES_NEW : la transaction de l'appelant est SUSPENDUE et une nouvelle transaction
 * est créée puis validée à la fin de journaliser(). La ligne d'audit est donc conservée
 * même si la commande qui l'a appelée est ensuite annulée (rollback).
 */
@Stateless
public class AuditService {

    private static final Logger LOG = Logger.getLogger(AuditService.class.getName());

    @Inject
    private AuditDao auditDao;

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void journaliser(String message) {
        try {
            auditDao.ajouter(message);
        } catch (DonneesException e) {
            // Un problème d'audit (table absente...) ne doit jamais bloquer une commande
            LOG.log(Level.WARNING, "Audit impossible : " + message, e);
        }
    }
}

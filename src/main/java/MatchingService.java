import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;

public class MatchingService {

    // 1. The Core Calculation Logic (Static Utility)
    public static double calculateScore(List<String> candidateSkills, List<String> requiredSkills) {
        if (requiredSkills == null || requiredSkills.isEmpty()) return 100.0;
        if (candidateSkills == null || candidateSkills.isEmpty()) return 0.0;

        int matches = 0;
        List<String> normalizedCandidate = new ArrayList<>();
        for (String s : candidateSkills) normalizedCandidate.add(s.trim().toLowerCase());

        for (String req : requiredSkills) {
            if (normalizedCandidate.contains(req.trim().toLowerCase())) {
                matches++;
            }
        }
        return ((double) matches / requiredSkills.size()) * 100.0;
    }

    // 2. Update logic for a Candidate
    public static void updateCandidateScores(EntityManager em, Long candidateId) {
        Candidate candidate = em.find(Candidate.class, candidateId);
        
        List<Application> apps = em.createQuery(
            "SELECT a FROM Application a WHERE a.candidate.id = :cid", Application.class)
            .setParameter("cid", candidateId)
            .getResultList();

        for (Application app : apps) {
            double newScore = calculateScore(candidate.getSkills(), app.getOffer().getRequiredSkills());
            app.setMatchingScore(newScore);
        }
        // No need to commit here; the caller (Servlet) handles the transaction
    }

    // 3. Update logic for an Offer
    public static void updateOfferScores(EntityManager em, Long offerId) {
        JobOffer offer = em.find(JobOffer.class, offerId);
        
        List<Application> apps = em.createQuery(
            "SELECT a FROM Application a WHERE a.offer.id = :oid", Application.class)
            .setParameter("oid", offerId)
            .getResultList();

        for (Application app : apps) {
            double newScore = calculateScore(app.getCandidate().getSkills(), offer.getRequiredSkills());
            app.setMatchingScore(newScore);
        }
    }
}
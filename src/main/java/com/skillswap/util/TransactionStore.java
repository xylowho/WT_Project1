package com.skillswap.util;

import com.skillswap.dao.TransactionDAO;
import com.skillswap.model.Transaction;
import java.util.*;
import java.util.stream.Collectors;

public class TransactionStore {
    private static final Map<String, Transaction> transactions = new LinkedHashMap<>();
    private static final Object lock = new Object();

    /**
     * Create a new transaction (skill request)
     */
    public static String create(String skillId, String studentId, String tutorId, 
                                int credits, double hours, String sessionDate, String sessionTime, String notes) {
        try {
            return TransactionDAO.create(skillId, studentId, tutorId, credits, hours, sessionDate, sessionTime, notes);
        } catch (Exception e) {
            String id = UUID.randomUUID().toString();
            Transaction t = new Transaction(id, studentId, tutorId, skillId, hours, credits, sessionDate, sessionTime, notes);
            synchronized (lock) { transactions.put(id, t); }
            return id;
        }
    }

    /**
     * Get transaction by ID
     */
    public static Transaction findById(String id) {
        try { return TransactionDAO.findById(id); } catch (Exception ignore) { synchronized (lock) { return transactions.get(id); } }
    }

    /**
     * Get all transactions for a user (as student or tutor)
     */
    public static List<Transaction> findForUser(String userId) {
        try { return TransactionDAO.findForUser(userId); } catch (Exception ignore) { synchronized (lock) { return transactions.values().stream().filter(t -> t.getStudentId().equals(userId) || t.getTutorId().equals(userId)).sorted(Comparator.comparing(Transaction::getCreatedDate).reversed()).collect(Collectors.toList()); } }
    }

    /**
     * Get transactions where user is the student (requester)
     */
    public static List<Transaction> findByStudent(String studentId) {
        try { return TransactionDAO.findForUser(studentId); } catch (Exception ignore) { synchronized (lock) { return transactions.values().stream().filter(t -> t.getStudentId().equals(studentId)).sorted(Comparator.comparing(Transaction::getCreatedDate).reversed()).collect(Collectors.toList()); } }
    }

    /**
     * Get transactions where user is the tutor (provider)
     */
    public static List<Transaction> findByTutor(String tutorId) {
        try { return TransactionDAO.findForUser(tutorId); } catch (Exception ignore) { synchronized (lock) { return transactions.values().stream().filter(t -> t.getTutorId().equals(tutorId)).sorted(Comparator.comparing(Transaction::getCreatedDate).reversed()).collect(Collectors.toList()); } }
    }

    /**
     * Get transactions for a specific skill
     */
    public static List<Transaction> findBySkill(String skillId) {
        try { List<Transaction> all = TransactionDAO.findAll(); List<Transaction> res = new ArrayList<>(); for (Transaction t : all) if (t.getSkillId().equals(skillId)) res.add(t); return res; } catch (Exception ignore) { synchronized (lock) { return transactions.values().stream().filter(t -> t.getSkillId().equals(skillId)).collect(Collectors.toList()); } }
    }

    /**
     * Update transaction status and timestamps
     */
    public static boolean updateStatus(String transactionId, String newStatus) {
        try { return TransactionDAO.updateStatus(transactionId, newStatus); } catch (Exception ignore) { synchronized (lock) { Transaction t = transactions.get(transactionId); if (t == null) return false; t.setStatus(newStatus); t.setUpdatedDate(new Date()); return true; } }
    }

    /**
     * Delete/cancel transaction
     */
    public static boolean delete(String transactionId) {
        try { return TransactionDAO.delete(transactionId); } catch (Exception ignore) { synchronized (lock) { return transactions.remove(transactionId) != null; } }
    }

    /**
     * Get all transactions (for admin use)
     */
    public static List<Transaction> findAll() {
        try { return TransactionDAO.findAll(); } catch (Exception ignore) { synchronized (lock) { return new ArrayList<>(transactions.values()); } }
    }

    /**
     * Clear all transactions (for testing)
     */
    public static void clear() {
        synchronized (lock) { transactions.clear(); }
    }

    /**
     * Get transaction count
     */
    public static int count() {
        try { return TransactionDAO.findAll().size(); } catch (Exception ignore) { synchronized (lock) { return transactions.size(); } }
    }
}

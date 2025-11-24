package com.skillswap.util;

import com.skillswap.dao.SkillDAO;
import com.skillswap.model.Skill;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SkillStore {
    private static final Map<String, Skill> store = new LinkedHashMap<>();

    public static List<Skill> findAll(){
        try {
            return SkillDAO.findAll();
        } catch (Exception ignore) {}
        return new ArrayList<>(store.values());
    }

    public static Skill findById(String id){
        try {
            return SkillDAO.findById(id);
        } catch (Exception ignore) {}
        return store.get(id);
    }

    public static Skill create(Skill s){
        try {
            String id = SkillDAO.create(s);
            s.setId(id);
            return s;
        } catch (Exception ignore) {
            store.put(s.getId(), s);
            return s;
        }
    }

    public static void save(Skill s){
        try { SkillDAO.update(s); } catch (Exception ignore) { store.put(s.getId(), s); }
    }

    public static void delete(String id){
        try { SkillDAO.delete(id); } catch (Exception ignore) { store.remove(id); }
    }
}

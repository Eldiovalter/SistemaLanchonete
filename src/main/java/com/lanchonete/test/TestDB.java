package com.lanchonete.test;

import com.lanchonete.util.DBUtil;
import java.sql.Connection;

public class TestDB {
    public static void main(String[] args) {
        try (Connection conn = DBUtil.getConnection()) {
            System.out.println("✅ Conexão bem-sucedida!");
        } catch (Exception e) {
            System.out.println("❌ Erro de conexão: " + e.getMessage());
        }
    }
}

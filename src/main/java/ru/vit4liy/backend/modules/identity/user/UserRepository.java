package ru.vit4liy.backend.modules.identity.user;

import ru.vit4liy.base.model.user.User;
import ru.vit4liy.rsc.DatabaseManager;
import ru.vit4liy.rsc.repository.EntityRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class eUserRepository extends EntityRepository<User> {
    public UserRepository(Class<User> clazz, DatabaseManager databaseManager) {
        super(clazz, databaseManager);
    }

    @Override
    protected String[] sqlTableAttributes() {
        return new String[]{
                "id", "{primary}",
                "username", "VARCHAR(32) UNIQUE NOT NULL",
                "passwordHash", "VARCHAR(128) NOT NULL",
                "role", "VARCHAR(16) NOT NULL",
        };
    }

    @Override
    protected User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("passwordHash"));
        u.setRole(rs.getString("role"));
        return u;
    }

    @Override
    protected void statementPrepare(PreparedStatement stmt, User user) throws SQLException {
        stmt.setString(1, user.getUsername());
        stmt.setString(2, user.getPasswordHash());
        stmt.setString(3, user.getRole());
    }

    @Override
    protected String[] getForeignKeysQueries() {
        return new String[0];
    }

    @Override
    protected String[] getCreateIndexesStatements() {
        return new String[0];
    }

    public Optional<User> findByUsername(String username) throws Exception{
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement("SELECT * FROM User WHERE username = ?")) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return Optional.of(map(rs)); }
        }
        return Optional.empty();
    }
}

package ru.vit4liy.backend.modules.identity.session;

import ru.vit4liy.base.model.session.Session;
import ru.vit4liy.rsc.DatabaseManager;
import ru.vit4liy.rsc.repository.EntityRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SessionRepository extends EntityRepository<Session> {
    public SessionRepository(DatabaseManager databaseManager) {
        super(Session.class, databaseManager);
    }

    @Override
    protected String[] sqlTableAttributes() {
        return new String[]{
                "id", "{primary}",
                "username", "VARCHAR(32) NOT NULL",
                "device", "VARCHAR(64) NOT NULL",
                "refresh_token", "VARCHAR(256) NOT NULL UNIQUE"
        };
    }

    @Override
    protected Session map(ResultSet rs) throws SQLException {
        Session s = new Session();
        s.setId(rs.getLong("id"));
        s.setUsername(rs.getString("username"));
        s.setDevice(rs.getString("device"));
        s.setRefreshToken(rs.getString("refresh_token"));
        return s;
    }

    @Override
    protected void statementPrepare(PreparedStatement stmt, Session session) throws SQLException {
        stmt.setString(1, session.getUsername());
        stmt.setString(2, session.getDevice());
        stmt.setString(3, session.getRefreshToken());
    }

    @Override
    protected String[] getForeignKeysQueries() {
        return new String[0];
    }

    @Override
    protected String[] getCreateIndexesStatements() {
        return new String[]{
                "CREATE INDEX idx_session_username ON Session(username)",
                "CREATE INDEX idx_session_device ON Session(device)",
                "CREATE INDEX idx_session_refresh_token ON Session(refresh_token)"
        };
    }

    public Optional<Session> findByRefreshToken(String refreshToken) throws SQLException {
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM Session WHERE refresh_token = ?")) {
            stmt.setString(1, refreshToken);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public Optional<Session> findByUsernameAndDevice(String username, String device) throws SQLException {
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM Session WHERE username = ? AND device = ?")) {
            stmt.setString(1, username);
            stmt.setString(2, device);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public List<Session> findByUsername(String username) throws SQLException {
        List<Session> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM Session WHERE username = ?")) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public void deleteByUsernameAndDevice(String username, String device) throws SQLException {
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM Session WHERE username = ? AND device = ?")) {
            stmt.setString(1, username);
            stmt.setString(2, device);
            stmt.executeUpdate();
        }
    }
}
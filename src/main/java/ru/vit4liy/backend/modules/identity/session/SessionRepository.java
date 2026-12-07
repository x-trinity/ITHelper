package ru.vit4liy.backend.modules.identity.session;

import ru.vit4liy.base.model.session.Session;
import ru.vit4liy.rsc.DatabaseManager;
import ru.vit4liy.rsc.repository.EntityRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SessionRepository extends EntityRepository<Session> {
    public SessionRepository(Class<Session> clazz, DatabaseManager databaseManager) {
        super(clazz, databaseManager);
    }

    @Override
    protected String[] sqlTableAttributes() {
        return new String[]{
                "id", "{primary}",
                "device", ""
        };
    }

    @Override
    protected Session map(ResultSet resultSet) throws SQLException {
        return null;
    }

    @Override
    protected void statementPrepare(PreparedStatement preparedStatement, Session session) throws SQLException {

    }

    @Override
    protected String[] getForeignKeysQueries() {
        return new String[0];
    }

    @Override
    protected String[] getCreateIndexesStatements() {
        return new String[0];
    }
}

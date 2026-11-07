package br.com.investcontrol.infrastructure.clients.repositories;

import br.com.investcontrol.domain.clients.Client;
import br.com.investcontrol.domain.clients.valueobjects.ProtectedCpf;
import br.com.investcontrol.domain.clients.valueobjects.Email;
import br.com.investcontrol.domain.clients.valueobjects.Name;
import br.com.investcontrol.domain.clients.valueobjects.Phone;
import br.com.investcontrol.domain.clients.repositories.ClientRepository;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.infrastructure.shared.database.ConnectionFactory;
import br.com.investcontrol.infrastructure.shared.database.DatabaseErrorTranslator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcClientRepository implements ClientRepository {

    private final ConnectionFactory factory;

    public JdbcClientRepository(ConnectionFactory factory) {
        this.factory = factory;
    }

    @Override
    public UUID add(Client client) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_client_create(?, ?, ?, ?::varchar, ?::uuid)")) {
            ps.setString(1, client.name().value());
            ps.setString(2, client.cpf().value());
            ps.setString(3, client.email().value());
            ps.setString(4, client.phone().map(Phone::value).orElse(null));
            ps.setNull(5, Types.NULL);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getObject(1, UUID.class);
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public void update(Client client) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_client_update(?, ?, ?, ?::varchar)")) {
            ps.setObject(1, client.id());
            ps.setString(2, client.name().value());
            ps.setString(3, client.email().value());
            ps.setString(4, client.phone().map(Phone::value).orElse(null));
            ps.execute();
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public void delete(UUID id) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_client_delete(?)")) {
            ps.setObject(1, id);
            ps.execute();
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public List<Client> listAll(Pagination pagination) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_client_list_all(?, ?)")) {
            ps.setInt(1, pagination.page());
            ps.setInt(2, pagination.size());
            try (ResultSet rs = ps.executeQuery()) {
                List<Client> clients = new ArrayList<>();
                while (rs.next()) {
                    clients.add(map(rs));
                }
                return clients;
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public Optional<Client> findById(UUID id) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_client_get_by_id(?)")) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public List<Client> findByName(Name name, Pagination pagination) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_client_get_by_name(?, ?, ?)")) {
            ps.setString(1, name.value());
            ps.setInt(2, pagination.page());
            ps.setInt(3, pagination.size());
            try (ResultSet rs = ps.executeQuery()) {
                List<Client> clients = new ArrayList<>();
                while (rs.next()) {
                    clients.add(map(rs));
                }
                return clients;
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    private static Client map(ResultSet rs) throws SQLException {
        return Client.restore(
                rs.getObject("client_id", UUID.class),
                Name.of(rs.getString("name")),
                ProtectedCpf.restore(rs.getString("cpf")),
                Email.of(rs.getString("email")),
                Phone.ofNullable(rs.getString("phone")));
    }
}

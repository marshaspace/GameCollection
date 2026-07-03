package com.gamecollection.dao;

import com.gamecollection.db.DatabaseConnection;
import com.gamecollection.model.Game;
import com.gamecollection.model.Platform;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GameDAO implements GenericDAO<Game> {

    private final Connection connection;

    private static final String SELECT_JOIN =
            "SELECT g.game_id, g.game_name, g.genre, g.status, g.rating, " +
                    "       p.platform_id, p.platform_name " +
                    "FROM games g " +
                    "JOIN platform p ON g.platform_id = p.platform_id ";

    public GameDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public boolean insert(Game game) {
        String sql = "INSERT INTO games (game_name, platform_id, genre, status, rating) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, game.getGameName());
            ps.setInt(2, game.getPlatform().getId());
            ps.setString(3, game.getGenre());
            ps.setString(4, game.getStatus());
            ps.setDouble(5, game.getRating());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(Game game) {
        String sql = "UPDATE games SET game_name = ?, platform_id = ?, genre = ?, status = ?, rating = ? WHERE game_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, game.getGameName());
            ps.setInt(2, game.getPlatform().getId());
            ps.setString(3, game.getGenre());
            ps.setString(4, game.getStatus());
            ps.setDouble(5, game.getRating());
            ps.setInt(6, game.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM games WHERE game_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Game findById(int id) {
        String sql = SELECT_JOIN + " WHERE g.game_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Game> findAll() {
        List<Game> list = new ArrayList<>();
        String sql = SELECT_JOIN + " ORDER BY g.game_id DESC";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Game> searchByName(String keyword) {
        List<Game> list = new ArrayList<>();
        String sql = SELECT_JOIN + " WHERE g.game_name LIKE ? ORDER BY g.game_id DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Game> filterByStatus(String status) {
        List<Game> list = new ArrayList<>();
        String sql = SELECT_JOIN + " WHERE g.status = ? ORDER BY g.game_id DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Game mapRow(ResultSet rs) throws SQLException {
        Platform platform = new Platform(rs.getInt("platform_id"), rs.getString("platform_name"));
        return new Game(
                rs.getInt("game_id"),
                rs.getString("game_name"),
                platform,
                rs.getString("genre"),
                rs.getString("status"),
                rs.getDouble("rating")
        );
    }
}
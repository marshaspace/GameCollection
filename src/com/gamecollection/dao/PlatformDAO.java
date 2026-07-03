package com.gamecollection.dao;

import com.gamecollection.db.DatabaseConnection;
import com.gamecollection.model.Platform;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlatformDAO implements GenericDAO<Platform> {

    private final Connection connection;

    public PlatformDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public boolean insert(Platform platform) {
        String sql = "INSERT INTO platform (platform_name) VALUES (?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, platform.getPlatformName());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(Platform platform) {
        String sql = "UPDATE platform SET platform_name = ? WHERE platform_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, platform.getPlatformName());
            ps.setInt(2, platform.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM platform WHERE platform_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Platform findById(int id) {
        String sql = "SELECT * FROM platform WHERE platform_id = ?";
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
    public List<Platform> findAll() {
        List<Platform> list = new ArrayList<>();
        String sql = "SELECT * FROM platform ORDER BY platform_name";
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

    private Platform mapRow(ResultSet rs) throws SQLException {
        return new Platform(rs.getInt("platform_id"), rs.getString("platform_name"));
    }
}
package com.auction.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.auction.model.AuctionItem;
import com.auction.util.DBConnection;

public class AuctionItemDAO {

    public List<AuctionItem> getLiveItems() throws SQLException {
        String sql = "SELECT * FROM vw_live_auctions";
        List<AuctionItem> items = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) items.add(mapLiveItem(rs));
        }
        return items;
    }

    public List<AuctionItem> getUpcomingItems() throws SQLException {
        String sql = "SELECT ai.*, c.name as category_name, u.full_name as seller_name " +
                     "FROM auction_items ai " +
                     "JOIN categories c ON c.category_id = ai.category_id " +
                     "JOIN users u ON u.user_id = ai.seller_id " +
                     "WHERE ai.status = 'upcoming' ORDER BY ai.start_time ASC";
        List<AuctionItem> items = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) items.add(mapItem(rs));
        }
        return items;
    }

    public boolean createAuction(AuctionItem item) throws SQLException {
        String sql = "INSERT INTO auction_items (seller_id, category_id, title, description, " +
                     "start_price, current_price, min_increment, start_time, end_time) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, item.getSellerId());
            stmt.setInt(2, item.getCategoryId());
            stmt.setString(3, item.getTitle());
            stmt.setString(4, item.getDescription());
            stmt.setBigDecimal(5, item.getStartPrice());
            stmt.setBigDecimal(6, item.getStartPrice());
            stmt.setBigDecimal(7, item.getMinIncrement());
            stmt.setTimestamp(8, item.getStartTime());
            stmt.setTimestamp(9, item.getEndTime());
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) item.setItemId(keys.getInt(1));
                return true;
            }
        }
        return false;
    }

    private AuctionItem mapLiveItem(ResultSet rs) throws SQLException {
        AuctionItem item = new AuctionItem();
        item.setItemId(rs.getInt("item_id"));
        item.setTitle(rs.getString("title"));
        item.setDescription(rs.getString("description"));
        item.setImageUrl(rs.getString("image_url"));
        item.setCategoryName(rs.getString("category"));
        item.setStartPrice(rs.getBigDecimal("start_price"));
        item.setCurrentPrice(rs.getBigDecimal("current_price"));
        item.setMinIncrement(rs.getBigDecimal("min_increment"));
        item.setEndTime(rs.getTimestamp("end_time"));
        item.setStatus(rs.getString("status"));
        item.setSellerName(rs.getString("seller_name"));
        item.setTotalBids(rs.getInt("total_bids"));
        return item;
    }

    private AuctionItem mapItem(ResultSet rs) throws SQLException {
        AuctionItem item = new AuctionItem();
        item.setItemId(rs.getInt("item_id"));
        item.setSellerId(rs.getInt("seller_id"));
        item.setCategoryId(rs.getInt("category_id"));
        item.setTitle(rs.getString("title"));
        item.setDescription(rs.getString("description"));
        item.setStartPrice(rs.getBigDecimal("start_price"));
        item.setCurrentPrice(rs.getBigDecimal("current_price"));
        item.setMinIncrement(rs.getBigDecimal("min_increment"));
        item.setStartTime(rs.getTimestamp("start_time"));
        item.setEndTime(rs.getTimestamp("end_time"));
        item.setStatus(rs.getString("status"));
        item.setCategoryName(rs.getString("category_name"));
        item.setSellerName(rs.getString("seller_name"));
        return item;
    }
}
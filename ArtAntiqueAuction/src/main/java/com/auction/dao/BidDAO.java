package com.auction.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.auction.model.Bid;
import com.auction.util.DBConnection;

public class BidDAO {

    public String placeBid(int itemId, int bidderId, double amount) throws SQLException {
        String sql = "{CALL sp_place_bid(?, ?, ?, ?)}";
        Connection conn = DBConnection.getConnection();
        try (CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setInt(1, itemId);
            stmt.setInt(2, bidderId);
            stmt.setDouble(3, amount);
            stmt.registerOutParameter(4, Types.VARCHAR);
            stmt.execute();
            return stmt.getString(4);
        }
    }

    public List<Bid> getUserBids(int userId) throws SQLException {
        String sql = "SELECT * FROM vw_user_bids WHERE bidder_id = ? ORDER BY bid_time DESC";
        List<Bid> bids = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Bid bid = new Bid();
                bid.setBidId(rs.getInt("bid_id"));
                bid.setItemId(rs.getInt("item_id"));
                bid.setBidderId(rs.getInt("bidder_id"));
                bid.setBidAmount(rs.getBigDecimal("bid_amount"));
                bid.setBidTime(rs.getTimestamp("bid_time"));
                bid.setWinning(rs.getBoolean("is_winning"));
                bid.setItemTitle(rs.getString("title"));
                bid.setItemStatus(rs.getString("status"));
                bid.setCurrentPrice(rs.getBigDecimal("current_price"));
                bid.setEndTime(rs.getTimestamp("end_time"));
                bid.setCategory(rs.getString("category"));
                bids.add(bid);
            }
        }
        return bids;
    }
}

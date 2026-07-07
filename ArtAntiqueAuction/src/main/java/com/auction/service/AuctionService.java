package com.auction.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import com.auction.dao.AuctionItemDAO;
import com.auction.dao.BidDAO;
import com.auction.model.AuctionItem;
import com.auction.model.Bid;

public class AuctionService {

    private final AuctionItemDAO itemDAO = new AuctionItemDAO();
    private final BidDAO bidDAO = new BidDAO();

    public List<AuctionItem> getLiveAuctions() {
        try {
            return itemDAO.getLiveItems();
        } catch (SQLException e) {
            System.err.println("Error fetching live auctions: " + e.getMessage());
            return null;
        }
    }

    public List<AuctionItem> getUpcomingAuctions() {
        try {
            return itemDAO.getUpcomingItems();
        } catch (SQLException e) {
            System.err.println("Error fetching upcoming auctions: " + e.getMessage());
            return null;
        }
    }

    public String placeBid(int itemId, int bidderId, String amountStr) {
        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0)
                return "ERROR: Invalid bid amount";
            return bidDAO.placeBid(itemId, bidderId, amount);
        } catch (NumberFormatException e) {
            return "ERROR: Please enter a valid amount";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public List<Bid> getUserBids(int userId) {
        try {
            return bidDAO.getUserBids(userId);
        } catch (SQLException e) {
            System.err.println("Error fetching user bids: " + e.getMessage());
            return null;
        }
    }

    public String createAuction(int sellerId, int categoryId, String title,
            String description, String startPrice,
            String minIncrement, String startTime, String endTime) {
        try {
            if (title == null || title.trim().isEmpty())
                return "ERROR: Title is required";
            if (description == null || description.trim().isEmpty())
                return "ERROR: Description is required";

            BigDecimal price = new BigDecimal(startPrice);
            BigDecimal increment = new BigDecimal(minIncrement);

            if (price.compareTo(BigDecimal.ZERO) <= 0)
                return "ERROR: Start price must be greater than 0";
            if (increment.compareTo(BigDecimal.ZERO) <= 0)
                return "ERROR: Minimum increment must be greater than 0";

            AuctionItem item = new AuctionItem();
            item.setSellerId(sellerId);
            item.setCategoryId(categoryId);
            item.setTitle(title.trim());
            item.setDescription(description.trim());
            item.setStartPrice(price);
            item.setMinIncrement(increment);
            item.setStartTime(Timestamp.valueOf(startTime));
            item.setEndTime(Timestamp.valueOf(endTime));

            boolean success = itemDAO.createAuction(item);
            return success ? "SUCCESS: Auction created!" : "ERROR: Failed to create auction";

        } catch (NumberFormatException e) {
            return "ERROR: Invalid price format";
        } catch (IllegalArgumentException e) {
            return "ERROR: Invalid date format. Use yyyy-MM-dd HH:mm:ss";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }
}

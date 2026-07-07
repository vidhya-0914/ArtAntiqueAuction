package com.auction.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Bid {

    private int bidId;
    private int itemId;
    private int bidderId;
    private BigDecimal bidAmount;
    private Timestamp bidTime;
    private boolean isWinning;
    private String itemTitle;
    private String itemStatus;
    private BigDecimal currentPrice;
    private Timestamp endTime;
    private String category;

    public Bid() {}

    public int getBidId() { return bidId; }
    public int getItemId() { return itemId; }
    public int getBidderId() { return bidderId; }
    public BigDecimal getBidAmount() { return bidAmount; }
    public Timestamp getBidTime() { return bidTime; }
    public boolean isWinning() { return isWinning; }
    public String getItemTitle() { return itemTitle; }
    public String getItemStatus() { return itemStatus; }
    public BigDecimal getCurrentPrice() { return currentPrice; }
    public Timestamp getEndTime() { return endTime; }
    public String getCategory() { return category; }

    public void setBidId(int bidId) { this.bidId = bidId; }
    public void setItemId(int itemId) { this.itemId = itemId; }
    public void setBidderId(int bidderId) { this.bidderId = bidderId; }
    public void setBidAmount(BigDecimal bidAmount) { this.bidAmount = bidAmount; }
    public void setBidTime(Timestamp bidTime) { this.bidTime = bidTime; }
    public void setWinning(boolean winning) { this.isWinning = winning; }
    public void setItemTitle(String itemTitle) { this.itemTitle = itemTitle; }
    public void setItemStatus(String itemStatus) { this.itemStatus = itemStatus; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }
    public void setEndTime(Timestamp endTime) { this.endTime = endTime; }
    public void setCategory(String category) { this.category = category; }
}

package com.auction.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class AuctionItem {

    private int itemId;
    private int sellerId;
    private int categoryId;
    private String title;
    private String description;
    private String imageUrl;
    private BigDecimal startPrice;
    private BigDecimal currentPrice;
    private BigDecimal minIncrement;
    private Timestamp startTime;
    private Timestamp endTime;
    private String status;
    private String categoryName;
    private String sellerName;
    private int totalBids;

    public AuctionItem() {}

    public int getItemId() { return itemId; }
    public int getSellerId() { return sellerId; }
    public int getCategoryId() { return categoryId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public BigDecimal getStartPrice() { return startPrice; }
    public BigDecimal getCurrentPrice() { return currentPrice; }
    public BigDecimal getMinIncrement() { return minIncrement; }
    public Timestamp getStartTime() { return startTime; }
    public Timestamp getEndTime() { return endTime; }
    public String getStatus() { return status; }
    public String getCategoryName() { return categoryName; }
    public String getSellerName() { return sellerName; }
    public int getTotalBids() { return totalBids; }

    public void setItemId(int itemId) { this.itemId = itemId; }
    public void setSellerId(int sellerId) { this.sellerId = sellerId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setStartPrice(BigDecimal startPrice) { this.startPrice = startPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }
    public void setMinIncrement(BigDecimal minIncrement) { this.minIncrement = minIncrement; }
    public void setStartTime(Timestamp startTime) { this.startTime = startTime; }
    public void setEndTime(Timestamp endTime) { this.endTime = endTime; }
    public void setStatus(String status) { this.status = status; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    public void setTotalBids(int totalBids) { this.totalBids = totalBids; }
}

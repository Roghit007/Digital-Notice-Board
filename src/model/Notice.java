package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Notice implements Serializable {
    private static final long serialVersionUID = 1L;

    private String        id;
    private String        title;
    private String        description;
    private LocalDate     date;
    private boolean       priority;
    private LocalDate     createdDate;
    private String        category;
    private String        postedBy;
    private boolean       archived;
    private LocalDateTime postedAt;
    private boolean       deleted = false;
    private LocalDate     expiryDate = null;           // NEW: expiry
    private Set<String>   readBy = new HashSet<>();    // NEW: read/unread tracking

    public Notice(String title, String description, String category,
                  String postedBy, LocalDate date, boolean priority) {
        this.id          = UUID.randomUUID().toString();
        this.title       = title;
        this.description = description;
        this.category    = category;
        this.postedBy    = postedBy;
        this.date        = date;
        this.priority    = priority;
        this.createdDate = LocalDate.now();
        this.postedAt    = LocalDateTime.now();
    }

    public String        getId()          { return id; }
    public String        getTitle()       { return title; }
    public String        getDescription() { return description; }
    public LocalDate     getDate()        { return date; }
    public boolean       isPriority()     { return priority; }
    public LocalDate     getCreatedDate() { return createdDate; }
    public String        getCategory()    { return category != null ? category : "General"; }
    public String        getPostedBy()    { return postedBy != null ? postedBy : "admin"; }
    public boolean       isArchived()     { return archived; }
    public LocalDateTime getPostedAt()    { return postedAt; }
    public boolean       isDeleted()      { return deleted; }
    public LocalDate     getExpiryDate()  { return expiryDate; }

    public boolean isExpired() {
        return expiryDate != null && LocalDate.now().isAfter(expiryDate);
    }

    public boolean isReadBy(String user) {
        return readBy != null && readBy.contains(user);
    }

    public void markReadBy(String user) {
        if (readBy == null) readBy = new HashSet<>();
        readBy.add(user);
    }

    public void setTitle(String t)           { this.title = t; }
    public void setDescription(String d)     { this.description = d; }
    public void setDate(LocalDate d)         { this.date = d; }
    public void setPriority(boolean p)       { this.priority = p; }
    public void setCategory(String c)        { this.category = c; }
    public void setArchived(boolean a)       { this.archived = a; }
    public void setDeleted(boolean d)        { this.deleted = d; }
    public void setExpiryDate(LocalDate e)   { this.expiryDate = e; }
}
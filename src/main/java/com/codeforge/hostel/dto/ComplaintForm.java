package com.codeforge.hostel.dto;

import com.codeforge.hostel.model.Category;
import com.codeforge.hostel.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ComplaintForm {

    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Title can be at most 120 characters")
    private String title;

    @NotBlank(message = "Please describe the problem")
    @Size(max = 2000, message = "Description can be at most 2000 characters")
    private String description;

    @NotNull(message = "Select a category")
    private Category category;

    @NotNull(message = "Select a priority")
    private Priority priority = Priority.MEDIUM;

    @Size(max = 100)
    private String location;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}

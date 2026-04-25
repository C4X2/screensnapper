package com.screensnapper.config;

import java.util.ArrayList;
import java.util.List;

public class Settings {
    private String saveDirectory;
    private String namingConvention;
    private String namingTemplate;
    private NamingStrategy namingStrategy;
    private List<Integer> hotkeyCodes;

    public Settings() {
        // Defaults
        this.saveDirectory = System.getProperty("user.home") + "/Screenshots";
        this.namingConvention = "Screenshot_yyyyMMdd_HHmmss";
        this.namingTemplate = "Screenshot_{n}";
        this.namingStrategy = NamingStrategy.TIMESTAMP;
        this.hotkeyCodes = new ArrayList<>();
        this.hotkeyCodes.add(57); // Space
    }

    // Getters and Setters
    public String getSaveDirectory() { return saveDirectory; }
    public void setSaveDirectory(String saveDirectory) { this.saveDirectory = saveDirectory; }

    public String getNamingConvention() { return namingConvention; }
    public void setNamingConvention(String namingConvention) { this.namingConvention = namingConvention; }

    public String getNamingTemplate() { return namingTemplate; }
    public void setNamingTemplate(String namingTemplate) { this.namingTemplate = namingTemplate; }

    public NamingStrategy getNamingStrategy() { return namingStrategy; }
    public void setNamingStrategy(NamingStrategy namingStrategy) { this.namingStrategy = namingStrategy; }

    public List<Integer> getHotkeyCodes() { return hotkeyCodes; }
    public void setHotkeyCodes(List<Integer> hotkeyCodes) { this.hotkeyCodes = hotkeyCodes; }
}

package com.naimur.authenticator.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_states")
public class UserState {
    @Id
    private Long chatId;

    @Column
    private String state;

    @Column
    private String tempData;

    public UserState() {}

    public UserState(Long chatId, String state, String tempData) {
        this.chatId = chatId;
        this.state = state;
        this.tempData = tempData;
    }

    public Long getChatId() { return chatId; }
    public void setChatId(Long chatId) { this.chatId = chatId; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getTempData() { return tempData; }
    public void setTempData(String tempData) { this.tempData = tempData; }
}

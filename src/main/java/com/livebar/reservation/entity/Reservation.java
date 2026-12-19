
package com.livebar.reservation.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservations")
public class Reservation {

    // 予約ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 予約者
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 利用日
    @Column(name = "reservation_date", nullable = false)
    private LocalDate reservationDate;

    // 開始時刻
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    // 終了時刻
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    // イベント名
    @Column(name = "event_name", nullable = false, length = 150)
    private String eventName;

    // 代表者名
    @Column(name = "representative_name", nullable = false, length = 100)
    private String representativeName;

    // 連絡先
    @Column(name = "contact_info", nullable = false, length = 255)
    private String contactInfo;

    // 備考
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    // 予約状態
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    // 予約受付日時
    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;

    // JPA用コンストラクタ
    public Reservation() {
    }

    // 登録前の初期設定
    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = "PENDING";
        }

        if (requestedAt == null) {
            requestedAt = LocalDateTime.now();
        }
    }

    // Getter / Setter
    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getRepresentativeName() {
        return representativeName;
    }

    public void setRepresentativeName(String representativeName) {
        this.representativeName = representativeName;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }
}

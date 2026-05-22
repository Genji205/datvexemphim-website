package com.example.webdatve.model;

import java.util.List;

public class CartItem {

    private int masuat;
    private List<String> seats;

    private String movieTitle;
    private String poster;
    private String cinema;
    private String room;
    private String time;
    private int total;

    public int getMasuat() {
        return masuat;
    }

    public void setMasuat(int masuat) {
        this.masuat = masuat;
    }

    public List<String> getSeats() {
        return seats;
    }

    public void setSeats(List<String> seats) {
        this.seats = seats;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public String getPoster() {
        return poster;
    }

    public void setPoster(String poster) {
        this.poster = poster;
    }

    public String getCinema() {
        return cinema;
    }

    public void setCinema(String cinema) {
        this.cinema = cinema;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }
// getters/setters đầy đủ
}

package com.hotel;
import jakarta.persistence.*;import java.time.*;import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity @Table(name="accounts") class Account {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @Column(unique=true,nullable=false) public String username; @JsonIgnore public String password; public String role; protected Account(){} Account(String u,String p,String r){username=u;password=p;role=r;}}
@Entity class Room {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public String hotel,number,type; public int price; protected Room(){} Room(String h,String n,String t,int p){hotel=h;number=n;type=t;price=p;}}
@Entity class Booking {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public Long roomId; public String customer,status; public LocalDate arrival,departure; public long total;}

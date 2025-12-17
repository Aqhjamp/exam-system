package com.exam.common.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "route_stop")
public class RouteStop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private BusRoute route;

    // 修改：去掉 examSession 关联，改为停靠点名称
    @Column(name = "stop_name", nullable = false)
    private String stopName;

    @Column(name = "stop_address", nullable = false)
    private String stopAddress;

    @Column(name = "stop_order", nullable = false)
    private Integer stopOrder;

    // getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BusRoute getRoute() { return route; }
    public void setRoute(BusRoute route) { this.route = route; }
    public String getStopName() { return stopName; }
    public void setStopName(String stopName) { this.stopName = stopName; }
    public String getStopAddress() { return stopAddress; }
    public void setStopAddress(String stopAddress) { this.stopAddress = stopAddress; }
    public Integer getStopOrder() { return stopOrder; }
    public void setStopOrder(Integer stopOrder) { this.stopOrder = stopOrder; }
}
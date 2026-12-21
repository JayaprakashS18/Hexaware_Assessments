package com.travelmate.dao;

import com.travelmate.entity.Tour;
import java.sql.SQLException;
import java.util.*;

/** JDBC service for the tour table. */
public class TourService extends AbstractJdbcService implements ITourService {
    public TourService() { super("Tour"); }
    @Override public Tour getTourById(int id)throws SQLException{Map<String,Object>r=repository.findById("Tour",id);return r.isEmpty()?null:toTour(r);}
    @Override public List<Tour> getAllTours()throws SQLException{List<Tour>v=new ArrayList<>();for(Map<String,Object>r:repository.findAll("Tour"))v.add(toTour(r));return v;}
    @Override public int addTour(Tour t)throws SQLException{return t==null?-1:repository.insert("Tour",Map.of("TourName",t.getTourName(),"City",t.getCity(),"SlotsAvailable",t.getSlotsAvailable(),"Price",t.getPrice()));}
    @Override public boolean updateTour(Tour t)throws SQLException{return t!=null&&repository.update("Tour",t.getTourID(),Map.of("TourName",t.getTourName(),"City",t.getCity(),"SlotsAvailable",t.getSlotsAvailable(),"Price",t.getPrice()));}
    @Override public boolean deleteTour(int id)throws SQLException{return repository.delete("Tour",id);}
    private Tour toTour(Map<String,Object>r){return new Tour((Integer)r.get("TourID"),(String)r.get("TourName"),(String)r.get("City"),((Number)r.get("SlotsAvailable")).intValue(),(java.math.BigDecimal)r.get("Price")); }
}

package com.telehealth.service;
import com.telehealth.dao.ReportDao;
import com.telehealth.exception.DatabaseOperationException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
public class ReportService {
    private final ReportDao reportDao; private final Supplier<Connection> connectionSupplier;
    public ReportService(ReportDao reportDao,Supplier<Connection> connectionSupplier){this.reportDao=reportDao;this.connectionSupplier=connectionSupplier;}
    public List<Map<String,Object>> appointmentsPerDoctorWeek(){try(Connection c=connectionSupplier.get()){return reportDao.appointmentsPerDoctorWeek(c);}catch(SQLException e){throw new DatabaseOperationException("Unable to retrieve appointments report.",e);}}
    public List<Map<String,Object>> mostPrescribedMedicines(){try(Connection c=connectionSupplier.get()){return reportDao.mostPrescribedMedicines(c);}catch(SQLException e){throw new DatabaseOperationException("Unable to retrieve medicines report.",e);}}
    public List<Map<String,Object>> revenuePerSpeciality(){try(Connection c=connectionSupplier.get()){return reportDao.revenuePerSpeciality(c);}catch(SQLException e){throw new DatabaseOperationException("Unable to retrieve revenue report.",e);}}
}

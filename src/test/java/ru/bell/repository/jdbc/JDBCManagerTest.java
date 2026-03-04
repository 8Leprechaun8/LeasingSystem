package ru.bell.repository.jdbc;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bell.dto.CarCriteria;
import ru.bell.dto.ClientCriteria;
import ru.bell.entity.Car;
import ru.bell.entity.CarStatus;
import ru.bell.entity.Client;
import ru.bell.repository.jdbc.thread.FileAndDBInitThread;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JDBCManagerTest {
/*
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/";
    private static final String ADMIN_USER = "postgres";
    private static final String ADMIN_PASSWORD = "postgres";
    private static final String DB_NAME = "postgres_bell";

    @Mock
    private Connection conn;

    @Mock
    private Statement stmt;

    @Mock
    private PreparedStatement pstmt;

    @Mock
    private ResultSet resultSet;

    @Mock
    private ObjectMapper objectMapper;

    @BeforeAll
    public static void init() {
        mockStatic(DriverManager.class);
    }

    @Test
    void saveCarTest_whenThreadIsAlive() {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(true);

            RuntimeException exception = assertThrows(RuntimeException.class, () -> jdbcManager.saveCar(new Car()));

            assertEquals("Данные еще загружаются, пожалуйста, подождите...", exception.getMessage());
            verifyNoInteractions(conn, pstmt);
        }
    }

    @Test
    void saveCarTest_whenSuccess() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {

            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "INSERT INTO cars (vin, brand, model, year, price, status) VALUES (?, ?, ?, ?, ?, ?)";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            Car car = createCar();
            doNothing().when(pstmt).setString(1, car.getVin());
            doNothing().when(pstmt).setString(2, car.getBrand());
            doNothing().when(pstmt).setString(3, car.getModel());
            doNothing().when(pstmt).setInt(4, car.getYear());
            doNothing().when(pstmt).setBigDecimal(5, car.getPrice());
            doNothing().when(pstmt).setString(6, car.getCarStatus().toString());
            when(pstmt.executeUpdate()).thenReturn(1);
            doNothing().when(pstmt).close();
            doNothing().when(conn).close();

            Car result = jdbcManager.saveCar(car);

            assertEquals(car, result);
            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, car.getVin());
            verify(pstmt).setString(2, car.getBrand());
            verify(pstmt).setString(3, car.getModel());
            verify(pstmt).setInt(4, car.getYear());
            verify(pstmt).setBigDecimal(5, car.getPrice());
            verify(pstmt).setString(6, car.getCarStatus().toString());
            verify(pstmt).executeUpdate();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt);
        }
    }

    @Test
    void saveCarTest_whenSQLException() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {

            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "INSERT INTO cars (vin, brand, model, year, price, status) VALUES (?, ?, ?, ?, ?, ?)";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            Car car = createCar();
            doNothing().when(pstmt).setString(1, car.getVin());
            doNothing().when(pstmt).setString(2, car.getBrand());
            doNothing().when(pstmt).setString(3, car.getModel());
            doNothing().when(pstmt).setInt(4, car.getYear());
            doNothing().when(pstmt).setBigDecimal(5, car.getPrice());
            doNothing().when(pstmt).setString(6, car.getCarStatus().toString());
            when(pstmt.executeUpdate()).thenThrow(SQLException.class);
            doNothing().when(pstmt).close();
            doNothing().when(conn).close();

            Car result = jdbcManager.saveCar(car);

            assertEquals(car, result);
            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, car.getVin());
            verify(pstmt).setString(2, car.getBrand());
            verify(pstmt).setString(3, car.getModel());
            verify(pstmt).setInt(4, car.getYear());
            verify(pstmt).setBigDecimal(5, car.getPrice());
            verify(pstmt).setString(6, car.getCarStatus().toString());
            verify(pstmt).executeUpdate();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt);
        }
    }

    @Test
    void findAllCarTest_whenThreadIsAlive() {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(true);

            RuntimeException exception = assertThrows(RuntimeException.class, () -> jdbcManager.findAllCar());

            assertEquals("Данные еще загружаются, пожалуйста, подождите...", exception.getMessage());
            verifyNoInteractions(conn, pstmt);
        }
    }

    @Test
    void findAllCarTest_whenSuccess() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars";
            when(conn.createStatement()).thenReturn(stmt);
            when(stmt.executeQuery(sql)).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true, true, false);
            when(resultSet.getString("vin")).thenReturn("11111111111111111", "22222222222222222");
            when(resultSet.getString("brand")).thenReturn("brand1", "brand2");
            when(resultSet.getString("model")).thenReturn("model1", "model2");
            when(resultSet.getInt("year")).thenReturn(2020, 2025);
            when(resultSet.getBigDecimal("price"))
                    .thenReturn(new BigDecimal(500000), new BigDecimal(600000));
            when(resultSet.getString("status")).thenReturn("AVAILABLE", "IN_LEASING");
            List<Car> carList = createCarList();

            List<Car> result = jdbcManager.findAllCar();

            assertNotNull(result);
            assertEquals(2, result.size());
            assertEquals(carList.get(0), result.get(0));
            assertEquals(carList.get(1), result.get(1));
            verify(conn).createStatement();
            verify(resultSet, times(3)).next();
            verify(resultSet, times(2)).getString("vin");
            verify(resultSet, times(2)).getString("brand");
            verify(resultSet, times(2)).getString("model");
            verify(resultSet, times(2)).getInt("year");
            verify(resultSet, times(2)).getBigDecimal("price");
            verify(resultSet, times(2)).getString("status");
            verify(resultSet).close();
            verify(stmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, stmt, resultSet);
        }
    }

    @Test
    void findAllCarTest_whenSQLException() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars";
            when(conn.createStatement()).thenReturn(stmt);
            when(stmt.executeQuery(sql)).thenThrow(SQLException.class);

            List<Car> result = jdbcManager.findAllCar();

            assertNotNull(result);
            assertEquals(0, result.size());
            verify(conn).createStatement();
            verify(stmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, stmt, resultSet);
        }
    }

    @Test
    void findAllByCarStatusTest_whenThreadIsAlive() {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(true);

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> jdbcManager.findAllByCarStatus(CarStatus.AVAILABLE));

            assertEquals("Данные еще загружаются, пожалуйста, подождите...", exception.getMessage());
            verifyNoInteractions(conn, pstmt);
        }
    }

    @Test
    void findAllByCarStatusTest_whenSuccess() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars WHERE status = '" + CarStatus.AVAILABLE.toString() + "'";
            when(conn.createStatement()).thenReturn(stmt);
            when(stmt.executeQuery(sql)).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true,  false);
            when(resultSet.getString("vin")).thenReturn("11111111111111111");
            when(resultSet.getString("brand")).thenReturn("brand1");
            when(resultSet.getString("model")).thenReturn("model1");
            when(resultSet.getInt("year")).thenReturn(2020);
            when(resultSet.getBigDecimal("price")).thenReturn(new BigDecimal(500000));
            when(resultSet.getString("status")).thenReturn("AVAILABLE");
            List<Car> carList = List.of(createCar());

            List<Car> result = jdbcManager.findAllByCarStatus(CarStatus.AVAILABLE);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(carList.get(0), result.get(0));
            verify(conn).createStatement();
            verify(resultSet, times(2)).next();
            verify(resultSet, times(1)).getString("vin");
            verify(resultSet, times(1)).getString("brand");
            verify(resultSet, times(1)).getString("model");
            verify(resultSet, times(1)).getInt("year");
            verify(resultSet, times(1)).getBigDecimal("price");
            verify(resultSet, times(1)).getString("status");
            verify(resultSet).close();
            verify(stmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, stmt, resultSet);
        }
    }

    @Test
    void findAllByCarStatusTest_whenSQLException() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars WHERE status = '" + CarStatus.AVAILABLE.toString() + "'";
            when(conn.createStatement()).thenReturn(stmt);
            when(stmt.executeQuery(sql)).thenThrow(SQLException.class);

            List<Car> result = jdbcManager.findAllByCarStatus(CarStatus.AVAILABLE);

            assertNotNull(result);
            assertEquals(0, result.size());
            verify(conn).createStatement();
            verify(stmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, stmt, resultSet);
        }
    }

    @Test
    void findAllByCriteriaCarTest_whenThreadIsAlive() {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(true);

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> jdbcManager.findAllByCriteriaCar(new CarCriteria()));

            assertEquals("Данные еще загружаются, пожалуйста, подождите...", exception.getMessage());
            verifyNoInteractions(conn, pstmt);
        }
    }

    @Test
    void findAllByCriteriaCarTest_whenSuccess_whenWithoutCriteria() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            CarCriteria carCriteria = new CarCriteria(null, null, null, null);
            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            when(pstmt.executeQuery()).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true,  false);
            when(resultSet.getString("vin")).thenReturn("11111111111111111");
            when(resultSet.getString("brand")).thenReturn("brand1");
            when(resultSet.getString("model")).thenReturn("model1");
            when(resultSet.getInt("year")).thenReturn(2020);
            when(resultSet.getBigDecimal("price")).thenReturn(new BigDecimal(500000));
            when(resultSet.getString("status")).thenReturn("AVAILABLE");
            List<Car> carList = List.of(createCar());

            List<Car> result = jdbcManager.findAllByCriteriaCar(carCriteria);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(carList.get(0), result.get(0));
            verify(conn).prepareStatement(sql);
            verify(pstmt).executeQuery();
            verify(resultSet, times(2)).next();
            verify(resultSet, times(1)).getString("vin");
            verify(resultSet, times(1)).getString("brand");
            verify(resultSet, times(1)).getString("model");
            verify(resultSet, times(1)).getInt("year");
            verify(resultSet, times(1)).getBigDecimal("price");
            verify(resultSet, times(1)).getString("status");
            verify(resultSet).close();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt, resultSet);
        }
    }

    @Test
    void findAllByCriteriaCarTest_whenSuccess_whenCriteriaIsOnlyBrand() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            CarCriteria carCriteria = new CarCriteria(null, "brand1", null, null);
            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars WHERE brand = ?";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            doNothing().when(pstmt).setString(1, carCriteria.getBrand());
            when(pstmt.executeQuery()).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true,  false);
            when(resultSet.getString("vin")).thenReturn("11111111111111111");
            when(resultSet.getString("brand")).thenReturn("brand1");
            when(resultSet.getString("model")).thenReturn("model1");
            when(resultSet.getInt("year")).thenReturn(2020);
            when(resultSet.getBigDecimal("price")).thenReturn(new BigDecimal(500000));
            when(resultSet.getString("status")).thenReturn("AVAILABLE");
            List<Car> carList = List.of(createCar());

            List<Car> result = jdbcManager.findAllByCriteriaCar(carCriteria);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(carList.get(0), result.get(0));
            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, carCriteria.getBrand());
            verify(pstmt).executeQuery();
            verify(resultSet, times(2)).next();
            verify(resultSet, times(1)).getString("vin");
            verify(resultSet, times(1)).getString("brand");
            verify(resultSet, times(1)).getString("model");
            verify(resultSet, times(1)).getInt("year");
            verify(resultSet, times(1)).getBigDecimal("price");
            verify(resultSet, times(1)).getString("status");
            verify(resultSet).close();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt, resultSet);
        }
    }

    @Test
    void findAllByCriteriaCarTest_whenSuccess_whenCriteriaIsOnlyBrandAndModel() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            CarCriteria carCriteria = new CarCriteria(null, "brand1", "model1", 0);
            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars WHERE brand = ? AND model = ?";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            doNothing().when(pstmt).setString(1, carCriteria.getBrand());
            doNothing().when(pstmt).setString(2, carCriteria.getModel());
            when(pstmt.executeQuery()).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true,  false);
            when(resultSet.getString("vin")).thenReturn("11111111111111111");
            when(resultSet.getString("brand")).thenReturn("brand1");
            when(resultSet.getString("model")).thenReturn("model1");
            when(resultSet.getInt("year")).thenReturn(2020);
            when(resultSet.getBigDecimal("price")).thenReturn(new BigDecimal(500000));
            when(resultSet.getString("status")).thenReturn("AVAILABLE");
            List<Car> carList = List.of(createCar());

            List<Car> result = jdbcManager.findAllByCriteriaCar(carCriteria);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(carList.get(0), result.get(0));
            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, carCriteria.getBrand());
            verify(pstmt).setString(2, carCriteria.getModel());
            verify(pstmt).executeQuery();
            verify(resultSet, times(2)).next();
            verify(resultSet, times(1)).getString("vin");
            verify(resultSet, times(1)).getString("brand");
            verify(resultSet, times(1)).getString("model");
            verify(resultSet, times(1)).getInt("year");
            verify(resultSet, times(1)).getBigDecimal("price");
            verify(resultSet, times(1)).getString("status");
            verify(resultSet).close();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt, resultSet);
        }
    }

    @Test
    void findAllByCriteriaCarTest_whenSuccess_whenCriteriaIsOnlyBrandAndYear() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            CarCriteria carCriteria = new CarCriteria(null, "brand1", "", 2020);
            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars WHERE brand = ? AND year = ?";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            doNothing().when(pstmt).setString(1, carCriteria.getBrand());
            doNothing().when(pstmt).setInt(2, carCriteria.getYear());
            when(pstmt.executeQuery()).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true,  false);
            when(resultSet.getString("vin")).thenReturn("11111111111111111");
            when(resultSet.getString("brand")).thenReturn("brand1");
            when(resultSet.getString("model")).thenReturn("model1");
            when(resultSet.getInt("year")).thenReturn(2020);
            when(resultSet.getBigDecimal("price")).thenReturn(new BigDecimal(500000));
            when(resultSet.getString("status")).thenReturn("AVAILABLE");
            List<Car> carList = List.of(createCar());

            List<Car> result = jdbcManager.findAllByCriteriaCar(carCriteria);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(carList.get(0), result.get(0));
            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, carCriteria.getBrand());
            verify(pstmt).setInt(2, carCriteria.getYear());
            verify(pstmt).executeQuery();
            verify(resultSet, times(2)).next();
            verify(resultSet, times(1)).getString("vin");
            verify(resultSet, times(1)).getString("brand");
            verify(resultSet, times(1)).getString("model");
            verify(resultSet, times(1)).getInt("year");
            verify(resultSet, times(1)).getBigDecimal("price");
            verify(resultSet, times(1)).getString("status");
            verify(resultSet).close();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt, resultSet);
        }
    }

    @Test
    void findAllByCriteriaCarTest_whenSuccess_whenCriteriaIsOnlyModel() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            CarCriteria carCriteria = new CarCriteria(null, null, "model1", null);
            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars WHERE model = ?";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            doNothing().when(pstmt).setString(1, carCriteria.getModel());
            when(pstmt.executeQuery()).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true,  false);
            when(resultSet.getString("vin")).thenReturn("11111111111111111");
            when(resultSet.getString("brand")).thenReturn("brand1");
            when(resultSet.getString("model")).thenReturn("model1");
            when(resultSet.getInt("year")).thenReturn(2020);
            when(resultSet.getBigDecimal("price")).thenReturn(new BigDecimal(500000));
            when(resultSet.getString("status")).thenReturn("AVAILABLE");
            List<Car> carList = List.of(createCar());

            List<Car> result = jdbcManager.findAllByCriteriaCar(carCriteria);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(carList.get(0), result.get(0));
            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, carCriteria.getModel());
            verify(pstmt).executeQuery();
            verify(resultSet, times(2)).next();
            verify(resultSet, times(1)).getString("vin");
            verify(resultSet, times(1)).getString("brand");
            verify(resultSet, times(1)).getString("model");
            verify(resultSet, times(1)).getInt("year");
            verify(resultSet, times(1)).getBigDecimal("price");
            verify(resultSet, times(1)).getString("status");
            verify(resultSet).close();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt, resultSet);
        }
    }

    @Test
    void findAllByCriteriaCarTest_whenSuccess_whenCriteriaIsOnlyModelAndYear() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            CarCriteria carCriteria = new CarCriteria(null,"", "model1", 2020);
            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars WHERE model = ? AND year = ?";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            doNothing().when(pstmt).setString(1, carCriteria.getModel());
            doNothing().when(pstmt).setInt(2, carCriteria.getYear());
            when(pstmt.executeQuery()).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true,  false);
            when(resultSet.getString("vin")).thenReturn("11111111111111111");
            when(resultSet.getString("brand")).thenReturn("brand1");
            when(resultSet.getString("model")).thenReturn("model1");
            when(resultSet.getInt("year")).thenReturn(2020);
            when(resultSet.getBigDecimal("price")).thenReturn(new BigDecimal(500000));
            when(resultSet.getString("status")).thenReturn("AVAILABLE");
            List<Car> carList = List.of(createCar());

            List<Car> result = jdbcManager.findAllByCriteriaCar(carCriteria);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(carList.get(0), result.get(0));
            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, carCriteria.getModel());
            verify(pstmt).setInt(2, carCriteria.getYear());
            verify(pstmt).executeQuery();
            verify(resultSet, times(2)).next();
            verify(resultSet, times(1)).getString("vin");
            verify(resultSet, times(1)).getString("brand");
            verify(resultSet, times(1)).getString("model");
            verify(resultSet, times(1)).getInt("year");
            verify(resultSet, times(1)).getBigDecimal("price");
            verify(resultSet, times(1)).getString("status");
            verify(resultSet).close();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt, resultSet);
        }
    }

    @Test
    void findAllByCriteriaCarTest_whenSuccess_whenCriteriaIsOnlyYear() throws SQLException {
        try(MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                    Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            CarCriteria carCriteria = new CarCriteria(null, null, null, 2020);
            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars WHERE year = ?";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            doNothing().when(pstmt).setInt(1, carCriteria.getYear());
            when(pstmt.executeQuery()).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true,  false);
            when(resultSet.getString("vin")).thenReturn("11111111111111111");
            when(resultSet.getString("brand")).thenReturn("brand1");
            when(resultSet.getString("model")).thenReturn("model1");
            when(resultSet.getInt("year")).thenReturn(2020);
            when(resultSet.getBigDecimal("price")).thenReturn(new BigDecimal(500000));
            when(resultSet.getString("status")).thenReturn("AVAILABLE");
            List<Car> carList = List.of(createCar());

            List<Car> result = jdbcManager.findAllByCriteriaCar(carCriteria);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(carList.get(0), result.get(0));
            verify(conn).prepareStatement(sql);
            verify(pstmt).setInt(1, carCriteria.getYear());
            verify(pstmt).executeQuery();
            verify(resultSet, times(2)).next();
            verify(resultSet, times(1)).getString("vin");
            verify(resultSet, times(1)).getString("brand");
            verify(resultSet, times(1)).getString("model");
            verify(resultSet, times(1)).getInt("year");
            verify(resultSet, times(1)).getBigDecimal("price");
            verify(resultSet, times(1)).getString("status");
            verify(resultSet).close();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt, resultSet);
        }
    }

    @Test
    void findAllByCriteriaCarTest_whenSuccess_whenCriteriaIsOnlyBrandAndModelAndYear() throws SQLException {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            CarCriteria carCriteria = new CarCriteria(null, "brand1", "model1", 2020);
            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars WHERE brand = ? AND model = ? AND year = ?";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            doNothing().when(pstmt).setString(1, carCriteria.getBrand());
            doNothing().when(pstmt).setString(2, carCriteria.getModel());
            doNothing().when(pstmt).setInt(3, carCriteria.getYear());
            when(pstmt.executeQuery()).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true, false);
            when(resultSet.getString("vin")).thenReturn("11111111111111111");
            when(resultSet.getString("brand")).thenReturn("brand1");
            when(resultSet.getString("model")).thenReturn("model1");
            when(resultSet.getInt("year")).thenReturn(2020);
            when(resultSet.getBigDecimal("price")).thenReturn(new BigDecimal(500000));
            when(resultSet.getString("status")).thenReturn("AVAILABLE");
            List<Car> carList = List.of(createCar());

            List<Car> result = jdbcManager.findAllByCriteriaCar(carCriteria);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(carList.get(0), result.get(0));
            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, carCriteria.getBrand());
            verify(pstmt).setString(2, carCriteria.getModel());
            verify(pstmt).setInt(3, carCriteria.getYear());
            verify(pstmt).executeQuery();
            verify(resultSet, times(2)).next();
            verify(resultSet, times(1)).getString("vin");
            verify(resultSet, times(1)).getString("brand");
            verify(resultSet, times(1)).getString("model");
            verify(resultSet, times(1)).getInt("year");
            verify(resultSet, times(1)).getBigDecimal("price");
            verify(resultSet, times(1)).getString("status");
            verify(resultSet).close();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt, resultSet);
        }
    }

    @Test
    void findAllByCriteriaCarTest_whenSQLExceptionForPreparedStatement() throws SQLException {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            CarCriteria carCriteria = new CarCriteria(null, "brand1", "model1", 2020);
            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars WHERE brand = ? AND model = ? AND year = ?";
            when(conn.prepareStatement(sql)).thenThrow(SQLException.class);

            List<Car> result = jdbcManager.findAllByCriteriaCar(carCriteria);

            assertNotNull(result);
            assertEquals(0, result.size());
            verify(conn).prepareStatement(sql);
            verify(conn).close();
            verifyNoMoreInteractions(conn);
            verifyNoInteractions(pstmt, resultSet);
        }
    }

    @Test
    void findAllByCriteriaCarTest_whenSQLExceptionForResultSet() throws SQLException {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            CarCriteria carCriteria = new CarCriteria(null, "brand1", "model1", 2020);
            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM cars WHERE brand = ? AND model = ? AND year = ?";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            doNothing().when(pstmt).setString(1, carCriteria.getBrand());
            doNothing().when(pstmt).setString(2, carCriteria.getModel());
            doNothing().when(pstmt).setInt(3, carCriteria.getYear());
            when(pstmt.executeQuery()).thenThrow(SQLException.class);

            List<Car> result = jdbcManager.findAllByCriteriaCar(carCriteria);

            assertNotNull(result);
            assertEquals(0, result.size());
            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, carCriteria.getBrand());
            verify(pstmt).setString(2, carCriteria.getModel());
            verify(pstmt).setInt(3, carCriteria.getYear());
            verify(pstmt).executeQuery();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt);
            verifyNoInteractions(resultSet);
        }
    }

    @Test
    void changeCarStatusTest_whenThreadIsAlive() {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(true);

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> jdbcManager.changeCarStatus("11111111111111111", CarStatus.IN_LEASING));

            assertEquals("Данные еще загружаются, пожалуйста, подождите...", exception.getMessage());
            verifyNoInteractions(conn, pstmt);
        }
    }

    @Test
    void changeCarStatusTest_whenSuccess() throws SQLException {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "UPDATE cars SET status = ? WHERE vin = ?";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            doNothing().when(pstmt).setString(1, CarStatus.IN_LEASING.toString());
            doNothing().when(pstmt).setString(2, "11111111111111111");
            when(pstmt.executeUpdate()).thenReturn(1);

            jdbcManager.changeCarStatus("11111111111111111", CarStatus.IN_LEASING);

            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, CarStatus.IN_LEASING.toString());
            verify(pstmt).setString(2, "11111111111111111");
            verify(pstmt).executeUpdate();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt);
        }
    }

    @Test
    void changeCarStatusTest_whenSQLException() throws SQLException {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "UPDATE cars SET status = ? WHERE vin = ?";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            doNothing().when(pstmt).setString(1, CarStatus.IN_LEASING.toString());
            doNothing().when(pstmt).setString(2, "11111111111111111");
            when(pstmt.executeUpdate()).thenThrow(SQLException.class);

            jdbcManager.changeCarStatus("11111111111111111", CarStatus.IN_LEASING);

            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, CarStatus.IN_LEASING.toString());
            verify(pstmt).setString(2, "11111111111111111");
            verify(pstmt).executeUpdate();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt);
        }
    }

    @Test
    void deleteCarTest_whenThreadIsAlive() {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(true);
            CarCriteria carCriteria = new CarCriteria("11111111111111111", null, null, null);

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> jdbcManager.deleteCar(carCriteria));

            assertEquals("Данные еще загружаются, пожалуйста, подождите...", exception.getMessage());
            verifyNoInteractions(conn, pstmt);
        }
    }

    @Test
    void deleteCarTest_whenSuccess() throws SQLException {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "DELETE FROM cars WHERE status = 'AVAILABLE' AND VIN = ?";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            doNothing().when(pstmt).setString(1, "11111111111111111");
            when(pstmt.executeUpdate()).thenReturn(1);
            CarCriteria carCriteria = new CarCriteria("11111111111111111", null, null, null);

            jdbcManager.deleteCar(carCriteria);

            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, "11111111111111111");
            verify(pstmt).executeUpdate();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt);
        }
    }

    @Test
    void deleteCarTest_whenSQLException() throws SQLException {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "DELETE FROM cars WHERE status = 'AVAILABLE' AND VIN = ?";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            doNothing().when(pstmt).setString(1, "11111111111111111");
            when(pstmt.executeUpdate()).thenThrow(SQLException.class);
            CarCriteria carCriteria = new CarCriteria("11111111111111111", null, null, null);

            jdbcManager.deleteCar(carCriteria);

            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, "11111111111111111");
            verify(pstmt).executeUpdate();
            verify(pstmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, pstmt);
        }
    }

    @Test
    void saveClientTest_whenThreadIsAlive() {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(true);

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> jdbcManager.saveClient(createClient()));

            assertEquals("Данные еще загружаются, пожалуйста, подождите...", exception.getMessage());
            verifyNoInteractions(conn, pstmt);
        }
    }

    @Test
    void saveClientTest_whenSuccess() throws SQLException {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "INSERT INTO clients (fio, passport, phone) VALUES (?, ?, ?)";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            Client client = createClient();
            doNothing().when(pstmt).setString(1, client.getFio());
            doNothing().when(pstmt).setString(2, client.getPassport());
            doNothing().when(pstmt).setString(3, client.getPhone());
            when(pstmt.executeUpdate()).thenReturn(1);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sqlRead = "SELECT * FROM clients WHERE id IN (SELECT max(id) AS id FROM clients)";
            when(conn.createStatement()).thenReturn(stmt);
            when(stmt.executeQuery(sqlRead)).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true,  false);
            when(resultSet.getInt("id")).thenReturn(1);
            when(resultSet.getString("fio")).thenReturn("Иванов Иван Иванович");
            when(resultSet.getString("passport")).thenReturn("1234 123456");
            when(resultSet.getString("phone")).thenReturn("+79027654433");

            Client savedClient = jdbcManager.saveClient(client);

            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, client.getFio());
            verify(pstmt).setString(2, client.getPassport());
            verify(pstmt).setString(3, client.getPhone());
            verify(pstmt).executeUpdate();

            verify(conn).createStatement();
            verify(stmt).executeQuery(sqlRead);
            verify(resultSet, times(2)).next();
            verify(resultSet).getInt("id");
            verify(resultSet).getString("fio");
            verify(resultSet).getString("passport");
            verify(resultSet).getString("phone");
            verify(resultSet).close();
            verify(stmt).close();
            verify(pstmt).close();
            verify(conn, times(2)).close();

            verifyNoMoreInteractions(conn, pstmt, stmt, resultSet);
        }
    }

    @Test
    void saveClientTest_whenSQLExceptionWhileWriting() throws SQLException {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "INSERT INTO clients (fio, passport, phone) VALUES (?, ?, ?)";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            Client client = createClient();
            doNothing().when(pstmt).setString(1, client.getFio());
            doNothing().when(pstmt).setString(2, client.getPassport());
            doNothing().when(pstmt).setString(3, client.getPhone());
            when(pstmt.executeUpdate()).thenThrow(SQLException.class);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sqlRead = "SELECT * FROM clients WHERE id IN (SELECT max(id) AS id FROM clients)";
            when(conn.createStatement()).thenReturn(stmt);
            when(stmt.executeQuery(sqlRead)).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true, false);
            when(resultSet.getInt("id")).thenReturn(1);
            when(resultSet.getString("fio")).thenReturn("Иванов Иван Иванович");
            when(resultSet.getString("passport")).thenReturn("1234 123456");
            when(resultSet.getString("phone")).thenReturn("+79027654433");

            Client savedClient = jdbcManager.saveClient(client);

            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, client.getFio());
            verify(pstmt).setString(2, client.getPassport());
            verify(pstmt).setString(3, client.getPhone());
            verify(pstmt).executeUpdate();

            assertEquals(client, savedClient);
            verify(conn).createStatement();
            verify(stmt).executeQuery(sqlRead);
            verify(resultSet, times(2)).next();
            verify(resultSet).getInt("id");
            verify(resultSet).getString("fio");
            verify(resultSet).getString("passport");
            verify(resultSet).getString("phone");
            verify(resultSet).close();
            verify(stmt).close();
            verify(pstmt).close();
            verify(conn, times(2)).close();

            verifyNoMoreInteractions(conn, pstmt, stmt, resultSet);
        }
    }

    @Test
    void saveClientTest_whenSQLExceptionWhileReading() throws SQLException {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "INSERT INTO clients (fio, passport, phone) VALUES (?, ?, ?)";
            when(conn.prepareStatement(sql)).thenReturn(pstmt);
            Client client = createClient();
            doNothing().when(pstmt).setString(1, client.getFio());
            doNothing().when(pstmt).setString(2, client.getPassport());
            doNothing().when(pstmt).setString(3, client.getPhone());
            when(pstmt.executeUpdate()).thenReturn(1);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sqlRead = "SELECT * FROM clients WHERE id IN (SELECT max(id) AS id FROM clients)";
            when(conn.createStatement()).thenReturn(stmt);
            when(stmt.executeQuery(sqlRead)).thenThrow(SQLException.class);

            Client savedClient = jdbcManager.saveClient(client);

            verify(conn).prepareStatement(sql);
            verify(pstmt).setString(1, client.getFio());
            verify(pstmt).setString(2, client.getPassport());
            verify(pstmt).setString(3, client.getPhone());
            verify(pstmt).executeUpdate();

            assertEquals(client, savedClient);
            verify(conn).createStatement();
            verify(stmt).executeQuery(sqlRead);
            verify(stmt).close();
            verify(pstmt).close();
            verify(conn, times(2)).close();

            verifyNoMoreInteractions(conn, pstmt, stmt, resultSet);
        }
    }

    @Test
    void findAllClientTest_whenThreadIsAlive() {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(true);

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> jdbcManager.findAllClient());

            assertEquals("Данные еще загружаются, пожалуйста, подождите...", exception.getMessage());
            verifyNoInteractions(conn, pstmt);
        }
    }

    @Test
    void findAllClientTest_whenSuccess() throws SQLException {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM clients";
            when(conn.createStatement()).thenReturn(stmt);
            when(stmt.executeQuery(sql)).thenReturn(resultSet);
            when(resultSet.next()).thenReturn(true,  false);
            when(resultSet.getInt("id")).thenReturn(1);
            when(resultSet.getString("fio")).thenReturn("Иванов Иван Иванович");
            when(resultSet.getString("passport")).thenReturn("1234 123456");
            when(resultSet.getString("phone")).thenReturn("+79027654433");
            List<Client> clientList = createClientList();

            List<Client> result = jdbcManager.findAllClient();

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(clientList.get(0), result.get(0));
            verify(conn).createStatement();
            verify(resultSet, times(2)).next();
            verify(resultSet, times(1)).getInt("id");
            verify(resultSet, times(1)).getString("fio");
            verify(resultSet, times(1)).getString("passport");
            verify(resultSet, times(1)).getString("phone");
            verify(resultSet).close();
            verify(stmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, stmt, resultSet);
        }
    }

    @Test
    void findAllClientTest_whenSQLException() throws SQLException {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(false);

            when(DriverManager.getConnection(DB_URL + DB_NAME, ADMIN_USER, ADMIN_PASSWORD)).thenReturn(conn);
            String sql = "SELECT * FROM clients";
            when(conn.createStatement()).thenReturn(stmt);
            when(stmt.executeQuery(sql)).thenThrow(SQLException.class);

            List<Client> result = jdbcManager.findAllClient();

            assertNotNull(result);
            assertEquals(0, result.size());
            verify(conn).createStatement();
            verify(stmt).close();
            verify(conn).close();
            verifyNoMoreInteractions(conn, stmt, resultSet);
        }
    }

    @Test
    void findAllClientByCriteriaClientTest_whenThreadIsAlive() {
        try (MockedConstruction<FileAndDBInitThread> mockFileAndDBInitThread =
                     Mockito.mockConstruction(FileAndDBInitThread.class)) {
            JDBCManager jdbcManager = new JDBCManager(objectMapper);
            when(mockFileAndDBInitThread.constructed().get(0).isAlive()).thenReturn(true);

            ClientCriteria clientCriteria = new ClientCriteria("Иванов Иван Иванович", "passport", "phone");
            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> jdbcManager.findAllClientByCriteriaClient(clientCriteria));

            assertEquals("Данные еще загружаются, пожалуйста, подождите...", exception.getMessage());
            verifyNoInteractions(conn, pstmt);
        }
    }

    private List<Client> createClientList() {
        return List.of(createClient());
    }

    private Client createClient() {
        Client client = new Client();
        client.setId(1);
        client.setFio("Иванов Иван Иванович");
        client.setPassport("1234 123456");
        client.setPhone("+79027654433");
        return client;
    }

    private List<Car> createCarList() {
        return List.of(createCar(), createCarAnother());
    }

    private Car createCar() {
        Car car = new Car();
        car.setVin("11111111111111111");
        car.setBrand("brand1");
        car.setModel("model1");
        car.setPrice(new BigDecimal(500000));
        car.setYear(2020);
        car.setCarStatus(CarStatus.AVAILABLE);
        return car;
    }

    private Car createCarAnother() {
        Car car = new Car();
        car.setVin("22222222222222222");
        car.setBrand("brand2");
        car.setModel("model2");
        car.setPrice(new BigDecimal(600000));
        car.setYear(2025);
        car.setCarStatus(CarStatus.IN_LEASING);
        return car;
    }

 */
}

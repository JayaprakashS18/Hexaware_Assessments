package com.example.booking.service;

import com.example.booking.exception.BookingException;
import com.example.booking.exception.PaymentFailedException;
import com.example.booking.model.Booking;
import com.example.booking.payment.PaymentGateway;
import com.example.booking.repository.BookingDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    @Mock BookingDao bookingDao;
    @Mock PaymentGateway paymentGateway;
    @InjectMocks BookingService bookingService;
    private Booking applicantBooking;

    @BeforeEach
    void setUp() {
        applicantBooking = new Booking("BK-101", "Arun", 2, new BigDecimal("1500.00"));
    }

    @AfterEach
    void tearDown() {
        applicantBooking = null;
    }

    @Test
    @Tag("smoke")
    @DisplayName("Creates a booking after successful payment")
    void createsBookingOnSuccessfulPayment() {
        when(paymentGateway.charge("BK-101", new BigDecimal("1500.00"))).thenReturn(true);
        when(bookingDao.save(applicantBooking)).thenReturn(applicantBooking);
        Booking result = bookingService.createBooking(applicantBooking);
        assertAll(() -> assertEquals("BK-101", result.getId()),
                  () -> assertEquals("Arun", result.getCustomerName()),
                  () -> assertEquals(2, result.getSeatCount()));
        verify(paymentGateway, times(1)).charge("BK-101", new BigDecimal("1500.00"));
        verify(bookingDao, times(1)).save(applicantBooking);
    }

    @Test
    @Tag("regression")
    @DisplayName("Does not save when payment is declined")
    void paymentDeclinedDoesNotSave() {
        when(paymentGateway.charge(anyString(), any())).thenReturn(false);
        assertThrows(PaymentFailedException.class, () -> bookingService.createBooking(applicantBooking));
        verify(bookingDao, never()).save(any());
    }

    @Test
    @Tag("regression")
    @DisplayName("Wraps payment gateway exceptions")
    void paymentGatewayExceptionIsWrapped() {
        when(paymentGateway.charge(anyString(), any())).thenThrow(new IllegalStateException("gateway offline"));
        PaymentFailedException error = assertThrows(PaymentFailedException.class,
                () -> bookingService.createBooking(applicantBooking));
        assertEquals("Payment processing failed", error.getMessage());
        verify(bookingDao, never()).save(any());
    }

    @Test
    @Tag("regression")
    @DisplayName("Wraps database save failures")
    void databaseFailureIsWrapped() {
        when(paymentGateway.charge(anyString(), any())).thenReturn(true);
        when(bookingDao.save(any())).thenThrow(new IllegalStateException("database unavailable"));
        BookingException error = assertThrows(BookingException.class,
                () -> bookingService.createBooking(applicantBooking));
        assertEquals("Could not save booking", error.getMessage());
    }

    @Test
    @DisplayName("Captures the booking sent to the DAO")
    void capturesSavedBooking() {
        when(paymentGateway.charge(anyString(), any())).thenReturn(true);
        when(bookingDao.save(any())).thenReturn(applicantBooking);
        bookingService.createBooking(applicantBooking);
        ArgumentCaptor<Booking> captor = ArgumentCaptor.forClass(Booking.class);
        verify(bookingDao).save(captor.capture());
        assertEquals("BK-101", captor.getValue().getId());
    }

    @Test
    @DisplayName("Rejects a null booking before calling collaborators")
    void rejectsNullBooking() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.createBooking(null));
        verifyNoInteractions(paymentGateway, bookingDao);
    }

    @Test
    @DisplayName("Rejects a zero-seat booking")
    void rejectsZeroSeats() {
        Booking invalid = new Booking("BK-102", "Mira", 0, new BigDecimal("100"));
        assertThrows(BookingException.class, () -> bookingService.createBooking(invalid));
        verifyNoInteractions(paymentGateway, bookingDao);
    }

    @ParameterizedTest(name = "requested seats {0} are valid: {1}")
    @CsvSource({"-2,false", "-1,false", "0,false", "1,true", "2,true", "10,true"})
    @DisplayName("Applies the seat availability rule")
    void seatAvailabilityCsv(int requestedSeats, boolean expected) {
        assertEquals(expected, bookingService.isSeatAvailable(requestedSeats));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5})
    @DisplayName("Accepts positive seat counts")
    void positiveSeatCountsAreAvailable(int seats) {
        assertTrue(bookingService.isSeatAvailable(seats));
    }

    @Test
    @DisplayName("Returns a booking when its ID exists")
    void returnsBookingWhenFound() {
        when(bookingDao.findById("BK-101")).thenReturn(Optional.of(applicantBooking));
        Optional<Booking> result = bookingService.findBooking("BK-101");
        assertTrue(result.isPresent());
        assertEquals("Arun", result.orElseThrow().getCustomerName());
    }

    @Test
    @DisplayName("Returns an empty Optional when booking is absent")
    void returnsEmptyWhenNotFound() {
        when(bookingDao.findById("missing")).thenReturn(Optional.empty());
        assertTrue(bookingService.findBooking("missing").isEmpty());
    }

    @Test
    @DisplayName("Rejects a null booking ID")
    void rejectsNullId() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.findBooking(null));
        verifyNoInteractions(bookingDao);
    }

    @Test
    @DisplayName("Rejects a blank booking ID")
    void rejectsBlankId() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.findBooking("   "));
        verifyNoInteractions(bookingDao);
    }

    @Test
    @DisplayName("Streams all bookings from the DAO")
    void streamsBookings() {
        Booking second = new Booking("BK-202", "Mira", 1, new BigDecimal("700"));
        when(bookingDao.findAll()).thenReturn(Stream.of(applicantBooking, second));
        List<Booking> results;
        try (Stream<Booking> stream = bookingService.streamBookings()) { results = stream.toList(); }
        assertEquals(2, results.size());
        assertEquals("BK-202", results.get(1).getId());
        verify(bookingDao, times(1)).findAll();
    }

    @Test
    @DisplayName("Propagates errors from the DAO stream method")
    void propagatesStreamDaoFailure() {
        when(bookingDao.findAll()).thenThrow(new IllegalStateException("read failed"));
        assertThrows(IllegalStateException.class, () -> bookingService.streamBookings());
    }

    @Test
    @DisplayName("Disabled: requires a live payment sandbox")
    @org.junit.jupiter.api.Disabled("External payment sandbox credentials are not part of this isolated unit-test project")
    void livePaymentSandboxIntegration() {
        fail("This integration test is intentionally disabled; unit tests mock PaymentGateway.");
    }
}

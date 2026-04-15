package com.debuggeandoideas.airdnd.service;

import com.debuggeandoideas.airdnd.Services.BookingService;
import com.debuggeandoideas.airdnd.Services.PaymentService;
import com.debuggeandoideas.airdnd.Services.RoomService;
import com.debuggeandoideas.airdnd.dto.BookingDto;
import com.debuggeandoideas.airdnd.helpers.MailHelper;
import com.debuggeandoideas.airdnd.repositories.BookingRepository;
import com.debuggeandoideas.airdnd.utils.DataDummy;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {

    @Mock
    private PaymentService paymentServiceMock;
    @Mock
    private RoomService roomServiceMock;
    //@Mock
    @Spy
    private BookingRepository bookingRepositoryMock;
    @Mock
    private MailHelper mailHelperMock;

    @InjectMocks
    private BookingService bookingService;

    @Test
    @DisplayName("getAvailablePlaceCount should works")
    void getAvailablePlaceCountTest(){
        when(this.roomServiceMock.findAllAvailableRooms())
                .thenReturn(DataDummy.default_rooms_list);

        var expected = 14;
        var result = this.bookingService.getAvailablePlaceCount();

        assertEquals(expected, result);
    }

    @Test
    @DisplayName("booking happy path should works")
    void bookingHappyPath(){
        final var roomId = UUID.randomUUID().toString();
        /*when(this.roomServiceMock.findAvailableRoom(DataDummy.default_booking_1))
                .thenReturn(DataDummy.default_rooms_list.get(0));*/

        doReturn(DataDummy.default_rooms_list.get(0))
                .when(this.roomServiceMock).findAvailableRoom(DataDummy.default_booking_1);

        /*when(this.bookingRepositoryMock.save(DataDummy.default_booking_1))
                .thenReturn(roomId);*/

        doReturn(roomId)
                .when(this.bookingRepositoryMock).save(DataDummy.default_booking_1);

        doNothing()
                .when(this.roomServiceMock).bookRoom(anyString());

        var result = this.bookingService.booking(DataDummy.default_booking_1);

        assertEquals(roomId, result);

        verify(this.roomServiceMock, times(1)).findAvailableRoom(any(BookingDto.class));
        verify(this.bookingRepositoryMock, times(1)).save(any(BookingDto.class));
        verify(this.roomServiceMock, times(1)).bookRoom(anyString());
    }

    @Test
    @DisplayName("booking unhappy path should works")
    void bookingUnHappyPath(){

        doReturn(DataDummy.default_rooms_list.get(0))
                .when(this.roomServiceMock).findAvailableRoom(DataDummy.default_booking_3);

        /*doThrow(new IllegalArgumentException("Max 3 guest"))
                .when(this.paymentServiceMock).pay(eq(DataDummy.default_booking_3), eq(320.0));*/

        when(this.paymentServiceMock.pay(any(BookingDto.class), anyDouble()))
                .thenThrow(new IllegalArgumentException("Max 3 guest"));


        Executable executable = () -> this.bookingService.booking(DataDummy.default_booking_3);
        assertThrows(IllegalArgumentException.class, executable);
    }

}

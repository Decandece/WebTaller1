package com.reservas.Reservaciones.mapper;

import com.reservas.Reservaciones.Dto.BookingDto;
import com.reservas.Reservaciones.Entities.Booking;
import com.reservas.Reservaciones.Entities.BookingItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;


@Mapper(
    componentModel = "spring",
    uses = {PassengerMapper.class, BookingItemMapper.class},
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface BookingMapper {


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", expression = "java(java.time.OffsetDateTime.now())")
    @Mapping(target = "passenger", ignore = true)
    @Mapping(target = "items", ignore = true)
    Booking toEntity(BookingDto.BookingCreateRequest dto);


    @Mapping(target = "passenger", source = "passenger")
    @Mapping(target = "items", source = "items")
    @Mapping(target = "totalAmount", source = "items", qualifiedByName = "calculateTotal")
    BookingDto.BookingResponse toResponse(Booking entity);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "passenger", ignore = true)
    @Mapping(target = "items", ignore = true)
    void updateEntity(@MappingTarget Booking entity, BookingDto.BookingUpdateRequest dto);


    @Named("calculateTotal")
    default BigDecimal calculateTotal(List<BookingItem> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .map(BookingItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

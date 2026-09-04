package com.hrattendance.service;

import com.hrattendance.dto.org.DepartmentRequest;
import com.hrattendance.dto.org.DepartmentResponse;
import com.hrattendance.dto.org.HolidayRequest;
import com.hrattendance.dto.org.HolidayResponse;
import com.hrattendance.dto.org.OfficeRequest;
import com.hrattendance.dto.org.OfficeResponse;
import com.hrattendance.dto.org.PositionRequest;
import com.hrattendance.dto.org.PositionResponse;
import com.hrattendance.dto.org.ShiftRequest;
import com.hrattendance.dto.org.ShiftResponse;
import com.hrattendance.entity.Department;
import com.hrattendance.entity.Holiday;
import com.hrattendance.entity.Office;
import com.hrattendance.entity.Position;
import com.hrattendance.entity.Shift;
import com.hrattendance.exception.ResourceNotFoundException;
import com.hrattendance.mapper.OrgMapper;
import com.hrattendance.repository.DepartmentRepository;
import com.hrattendance.repository.HolidayRepository;
import com.hrattendance.repository.OfficeRepository;
import com.hrattendance.repository.PositionRepository;
import com.hrattendance.repository.ShiftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CRUD for the supporting org-structure entities: departments, positions, offices (geofences), shifts, holidays. */
@Service
@RequiredArgsConstructor
public class OrgService {

    private final DepartmentRepository departmentRepository;
    private final PositionRepository positionRepository;
    private final OfficeRepository officeRepository;
    private final ShiftRepository shiftRepository;
    private final HolidayRepository holidayRepository;
    private final OrgMapper mapper;

    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        Department d = new Department();
        d.setName(request.name());
        d.setCode(request.code());
        return mapper.toResponse(departmentRepository.save(d));
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> listDepartments() {
        return departmentRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public PositionResponse createPosition(PositionRequest request) {
        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department " + request.departmentId() + " not found"));
        Position p = new Position();
        p.setTitle(request.title());
        p.setDepartment(department);
        return mapper.toResponse(positionRepository.save(p));
    }

    @Transactional(readOnly = true)
    public List<PositionResponse> listPositions() {
        return positionRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public OfficeResponse createOffice(OfficeRequest request) {
        Office o = new Office();
        o.setName(request.name());
        o.setAddress(request.address());
        o.setLatitude(request.latitude());
        o.setLongitude(request.longitude());
        o.setRadiusMeters(request.radiusMeters());
        return mapper.toResponse(officeRepository.save(o));
    }

    @Transactional(readOnly = true)
    public List<OfficeResponse> listOffices() {
        return officeRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public ShiftResponse createShift(ShiftRequest request) {
        Shift s = new Shift();
        s.setName(request.name());
        s.setStartTime(request.startTime());
        s.setEndTime(request.endTime());
        s.setBreakMinutes(request.breakMinutes());
        return mapper.toResponse(shiftRepository.save(s));
    }

    @Transactional(readOnly = true)
    public List<ShiftResponse> listShifts() {
        return shiftRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public HolidayResponse createHoliday(HolidayRequest request) {
        Holiday h = new Holiday();
        h.setName(request.name());
        h.setHolidayDate(request.holidayDate());
        h.setRecurring(request.recurring());
        return mapper.toResponse(holidayRepository.save(h));
    }

    @Transactional(readOnly = true)
    public List<HolidayResponse> listHolidays() {
        return holidayRepository.findAll().stream().map(mapper::toResponse).toList();
    }
}

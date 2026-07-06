package com.ps.conferenceplanner.service;

import com.ps.conferenceplanner.api.SessionCreateRequest;
import com.ps.conferenceplanner.api.SessionResponse;
import com.ps.conferenceplanner.api.SessionUpdateRequest;
import com.ps.conferenceplanner.data.SessionEntity;
import com.ps.conferenceplanner.data.SessionRepository;
import com.ps.conferenceplanner.error.BadRequestException;
import com.ps.conferenceplanner.error.NotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SessionService {
    private final SessionRepository sessionRepository;

    public SessionService(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    public List<SessionResponse> getAll(Optional<String> track, Optional<String> speaker) {
        List<SessionEntity> sessions;

        if (track.isPresent() && speaker.isPresent()) {
            sessions = sessionRepository.findByTrackIgnoreCase(track.get()).stream()
                    .filter(s -> s.getSpeaker().toLowerCase().contains(speaker.get().toLowerCase()))
                    .toList();
        } else if (track.isPresent()) {
            sessions = sessionRepository.findByTrackIgnoreCase(track.get());
        } else if (speaker.isPresent()) {
            sessions = sessionRepository.findBySpeakerContainingIgnoreCase(speaker.get());
        } else {
            sessions = sessionRepository.findAll();
        }
        return sessions.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public SessionResponse getById(Long id) {
        return sessionRepository
                .findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new NotFoundException("Session with id " + id + " does not exist"));
    }
    public SessionResponse addSession(SessionCreateRequest request) {
        validateTimes(request.startTime(), request.endTime());
        SessionEntity sessionEntity = new SessionEntity();
        mapToEntity(request, sessionEntity);
        return mapToResponse(sessionRepository.save(sessionEntity));
    }
    public SessionResponse updateSession(Long id, SessionUpdateRequest request) {
        validateTimes(request.startTime(), request.endTime());
        SessionEntity sessionEntity = sessionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Session with id " + id + " does not exist"));
        mapToEntity(request, sessionEntity);
        SessionEntity saved = sessionRepository.save(sessionEntity);
        return mapToResponse(saved);
    }

    public void deleteSession(Long id) {
        if (!sessionRepository.existsById(id)) {
            throw new NotFoundException("Session with id " + id + " does not exist");
        }
        sessionRepository.deleteById(id);
    }

    private void mapToEntity(SessionCreateRequest request, SessionEntity sessionEntity) {
        sessionEntity.setTitle(request.title());
        sessionEntity.setSpeaker(request.speaker());
        sessionEntity.setTrack(request.track());
        sessionEntity.setRoom(request.room());
        sessionEntity.setStartTime(request.startTime());
        sessionEntity.setEndTime(request.endTime());
    }

    private void mapToEntity(SessionUpdateRequest request, SessionEntity sessionEntity) {
        sessionEntity.setTitle(request.title());
        sessionEntity.setSpeaker(request.speaker());
        sessionEntity.setTrack(request.track());
        sessionEntity.setRoom(request.room());
        sessionEntity.setStartTime(request.startTime());
        sessionEntity.setEndTime(request.endTime());
    }

    private SessionResponse mapToResponse(SessionEntity entity) {
        return new SessionResponse(
          entity.getId(),
          entity.getTitle(),
          entity.getSpeaker(),
          entity.getStartTime(),
          entity.getEndTime(),
          entity.getRoom(),
          entity.getTrack()
        );
    }

    private void validateTimes(LocalDateTime start, LocalDateTime end) {
        if (end.isBefore(start)) {
            throw new BadRequestException("Session end time must be before start time");
        }
    }
}

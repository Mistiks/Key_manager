package org.example.key_manager.service;

import org.example.key_manager.entity.AccessKey;
import org.example.key_manager.repository.AccessKeyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccessKeyService {

    private final AccessKeyRepository accessKeyRepository;

    public AccessKeyService(AccessKeyRepository accessKeyRepository) {
        this.accessKeyRepository = accessKeyRepository;
    }

    public List<AccessKey> getAll() {
        return accessKeyRepository.findAll();
    }

    public void save(AccessKey key) {
        accessKeyRepository.save(key);
    }

    public void delete(Long id) {
        accessKeyRepository.deleteById(id);
    }

    public void block(Long id) {
        AccessKey key = accessKeyRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Идентификатор ключа не найден"));
        key.setBlocked(true);
        accessKeyRepository.save(key);
    }

    public void unblock(Long id) {
        AccessKey key = accessKeyRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Идентификатор ключа не найден"));
        key.setBlocked(false);
        accessKeyRepository.save(key);
    }
}

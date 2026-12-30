package com.payment.service;

import com.payment.model.PaymentModel;
import com.payment.util.FraudCheckStatus;
import com.payment.util.PaymentStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentStorageService {

    private static final String KEY_PREFIX = "payment1:";

    @Autowired
    private RedisTemplate<String, PaymentModel> redisTemplate;

    public void storePayment(PaymentModel payment) {
        redisTemplate.opsForValue().set(KEY_PREFIX + payment.getTransactionId(), payment);
    }

    public PaymentModel getPayment(String transactionId) {
        if (transactionId == null || transactionId.trim().isEmpty()) return null;
        String key = KEY_PREFIX + transactionId.trim();
        return redisTemplate.opsForValue().get(key);
    }

    public Optional<PaymentModel> getById(String transactionId) {
        return Optional.ofNullable(getPayment(transactionId));
    }

    public boolean exists(String transactionId) {
        return redisTemplate.hasKey(KEY_PREFIX + transactionId);
    }

    public boolean deleteById(String transactionId) {
        return Boolean.TRUE.equals(redisTemplate.delete(KEY_PREFIX + transactionId));
    }

    public boolean updateStatusById(String transactionId, PaymentStatus status) {
        PaymentModel payment = getPayment(transactionId);
        if (payment != null) {
            payment.setPaymentStatus(status);
            storePayment(payment);
            return true;
        }
        return false;
    }

    public boolean updateFraudCheckById(String transactionId, FraudCheckStatus fraudCheck, String reason) {
        PaymentModel payment = getPayment(transactionId);
        if (payment != null) {
            payment.setFraudCheck(fraudCheck);
            payment.setReason(reason);
            storePayment(payment);
            return true;
        }
        return false;
    }

    public ConcurrentHashMap<String, PaymentModel> getAllPayments() {
        ConcurrentHashMap<String, PaymentModel> result = new ConcurrentHashMap<>();
        Set<String> keys = redisTemplate.keys(KEY_PREFIX + "*");

        if (keys != null) {
            for (String key : keys) {
                String cleanKey = key.trim(); // Remove any whitespace
                if (!cleanKey.startsWith(KEY_PREFIX)) continue;

                PaymentModel model = redisTemplate.opsForValue().get(cleanKey);
                if (model != null) {
                    String id = cleanKey.substring(KEY_PREFIX.length());
                    result.put(id, model);
                }
            }
        }

        return result;
    }
    
}


//private static volatile PaymentStorageService _singleton;	

//public static PaymentStorageService instance() {
//
//	if (_singleton != null)
//		return _singleton;
//
//	else
//		synchronized (PaymentStorageService.class) {
//
//			if (_singleton == null)
//				_singleton = new PaymentStorageService();
//
//			return _singleton;
//		}
//}

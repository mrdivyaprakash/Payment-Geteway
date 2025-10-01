package com.nimblix.paymentgeteway.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

import jakarta.annotation.PostConstruct;


/**
 * Encapsulates the Razorpay client initialization.
 * - Reads API keys from application.properties (or env)
 * - Initializes a single RazorpayClient for reuse
 *
 */


@Service
	public class RazorpayClientService {

	    @Value("${razorpay.key}")
	    private String key;

	    @Value("${razorpay.secret}")
	    private String secret;

	    private RazorpayClient client;

	    @PostConstruct
	    public void init() throws RazorpayException {
	        client = new RazorpayClient(key, secret);
	    }

	    public RazorpayClient getClient() {
	        return client;
	    }
	}




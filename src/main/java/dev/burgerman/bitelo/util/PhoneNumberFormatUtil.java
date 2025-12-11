package dev.burgerman.bitelo.util;

import org.springframework.stereotype.Component;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber.PhoneNumber;

import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.InvalidPhoneFormat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class PhoneNumberFormatUtil {
    private static final PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();

    public static String formatToE164(String countryCode, String phoneNumber) {
        try {
            PhoneNumber parsedNumber = phoneUtil.parse(phoneNumber, countryCode);
            return phoneUtil.format(parsedNumber, PhoneNumberUtil.PhoneNumberFormat.E164);
        } catch (Exception e) {
            log.error("Error formatting phone number: {} with country code: {}", phoneNumber, countryCode, e);
            throw new InvalidPhoneFormat("Invalid phone number or country code", DomainErrorType.INVALID_PHONE_FORMAT);
        }
    }

    public static boolean isValidNumber(String countryCode, String phoneNumber) {
        try {
            PhoneNumber parsedNumber = phoneUtil.parse(phoneNumber, countryCode);
            return phoneUtil.isValidNumber(parsedNumber);
        } catch (Exception e) {
            log.error("Error validating phone number: {} with country code: {}", phoneNumber, countryCode, e);
            return false;
        }
    }

    public static boolean isValidE164Number(String e164PhoneNumber) {
        if (e164PhoneNumber == null || e164PhoneNumber.isEmpty()) {
            return false;
        }

        try {
            PhoneNumber parsedNumber = phoneUtil.parse(e164PhoneNumber, null);
            return phoneUtil.isValidNumber(parsedNumber);
        } catch (NumberParseException e) {
            return false;
        }
    }

    public static String extractNationalNumber(String completePhoneNumber) {
        try {
            PhoneNumber parsedNumber = phoneUtil.parse(completePhoneNumber, null);
            return String.valueOf(parsedNumber.getNationalNumber());
        } catch (Exception e) {
            log.error("Error extracting national number from: {}", completePhoneNumber, e);
            throw new InvalidPhoneFormat("Invalid complete phone number", DomainErrorType.INVALID_PHONE_FORMAT);
        }
    }

    public static String extractCountryCode(String completePhoneNumber) {
        try {
            PhoneNumber parsedNumber = phoneUtil.parse(completePhoneNumber, null);
            return String.valueOf(parsedNumber.getCountryCode());
        } catch (Exception e) {
            log.error("Error extracting country code from: {}", completePhoneNumber, e);
            throw new InvalidPhoneFormat("Invalid complete phone number", DomainErrorType.INVALID_PHONE_FORMAT);
        }
    }
}

export const BASIC_EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;
export const BASIC_PHONE_REGEX = /^\d{10}$/;

export function isValidBasicEmail(value: string | null | undefined): boolean {
  return BASIC_EMAIL_REGEX.test(String(value ?? '').trim());
}

export function isValidBasicPhone(value: string | null | undefined): boolean {
  const digits = String(value ?? '').replace(/\D/g, '');
  return BASIC_PHONE_REGEX.test(digits);
}

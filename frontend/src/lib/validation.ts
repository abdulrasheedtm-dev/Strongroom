export const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export interface PasswordRule {
    id: string;
    label: string;
    passed: boolean;
}

export function evaluatePassword(password: string): PasswordRule[] {
    return [
        {id: 'length', label: '8 to 72 characters', passed: password.length >= 8 && password.length <= 72},
        {id: 'digit', label: 'A number', passed: /\d/.test(password)},
        {id: 'lower', label: 'A lowercase letter', passed: /[a-z]/.test(password)},
        {id: 'upper', label: 'An uppercase letter', passed: /[A-Z]/.test(password)},
        {id: 'special', label: 'A symbol such as ! or @', passed: /[^A-Za-z0-9]/.test(password)},
    ];
}

export function isPasswordValid(password: string): boolean {
    return evaluatePassword(password).every((rule) => rule.passed);
}

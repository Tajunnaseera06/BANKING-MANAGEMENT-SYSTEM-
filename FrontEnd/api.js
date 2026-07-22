/**
 * Banking Management System - API Client Module
 * Interfaces with Spring Boot REST Backend on http://localhost:8080
 */

const API_BASE_URL = 'http://localhost:8080/api';

const API = {
  // Auth Token & Storage Helpers
  getToken() {
    return localStorage.getItem('bms_token');
  },

  setToken(token) {
    localStorage.setItem('bms_token', token);
  },

  getUser() {
    const u = localStorage.getItem('bms_user');
    return u ? JSON.parse(u) : null;
  },

  setUser(user) {
    localStorage.setItem('bms_user', JSON.stringify(user));
  },

  clearSession() {
    localStorage.removeItem('bms_token');
    localStorage.removeItem('bms_user');
  },

  // Central Request Handler
  async request(endpoint, options = {}) {
    const url = `${API_BASE_URL}${endpoint}`;
    const token = this.getToken();

    const headers = {
      'Content-Type': 'application/json',
      ...options.headers,
    };

    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }

    const config = {
      method: options.method || 'GET',
      headers,
      ...options,
    };

    if (options.body && typeof options.body === 'object') {
      config.body = JSON.stringify(options.body);
    }

    try {
      const response = await fetch(url, config);

      if (response.status === 401) {
        // Token expired or invalid
        this.clearSession();
        if (!window.location.hash.includes('login')) {
          window.dispatchEvent(new CustomEvent('session-expired'));
        }
      }

      const contentType = response.headers.get('content-type');
      let data;
      if (contentType && contentType.includes('application/json')) {
        data = await response.json();
      } else {
        data = await response.text();
      }

      if (!response.ok) {
        const errorMessage = (data && data.message) || (data && data.error) || (typeof data === 'string' && data) || 'Request failed';
        throw new Error(errorMessage);
      }

      return data;
    } catch (error) {
      console.error(`API Error [${endpoint}]:`, error);
      throw error;
    }
  },

  /* ==========================================================================
     Auth Endpoints (/api/auth)
     ========================================================================== */
  loginCustomer(username, password) {
    return this.request('/auth/login', {
      method: 'POST',
      body: { username, password }
    });
  },

  loginAdmin(username, password) {
    return this.request('/auth/admin/login', {
      method: 'POST',
      body: { username, password }
    });
  },

  registerCustomer(customerData) {
    return this.request('/auth/register-customer', {
      method: 'POST',
      body: customerData
    });
  },

  registerAdmin(adminData) {
    return this.request('/auth/register-admin', {
      method: 'POST',
      body: adminData
    });
  },

  /* ==========================================================================
     Customer Endpoints (/api/customer)
     ========================================================================== */
  getCustomerProfile() {
    return this.request('/customer/profile');
  },

  createCustomerProfile(customerData) {
    return this.request('/customer/profile', {
      method: 'POST',
      body: customerData
    });
  },

  updateCustomerProfile(customerData) {
    return this.request('/customer/profile', {
      method: 'PUT',
      body: customerData
    });
  },

  deleteCustomerProfile() {
    return this.request('/customer/profile', {
      method: 'DELETE'
    });
  },

  getCustomerAccounts() {
    return this.request('/customer/accounts');
  },

  getCustomerLoans() {
    return this.request('/customer/loans');
  },

  getCustomerTransactions() {
    return this.request('/customer/transactions');
  },

  applyCustomerLoan(loanData) {
    return this.request('/customer/loans', {
      method: 'POST',
      body: loanData
    });
  },

  /* ==========================================================================
     Admin Endpoints (/api/admin)
     ========================================================================== */
  getAdminDashboard() {
    return this.request('/admin/dashboard');
  },

  getAdminReports() {
    return this.request('/admin/reports');
  },

  getAllCustomers() {
    return this.request('/admin/customers');
  },

  createCustomerAdmin(customerData) {
    return this.request('/admin/customers', {
      method: 'POST',
      body: customerData
    });
  },

  updateCustomerAdmin(id, customerData) {
    return this.request(`/admin/customers/${id}`, {
      method: 'PUT',
      body: customerData
    });
  },

  deleteCustomerAdmin(id) {
    return this.request(`/admin/customers/${id}`, {
      method: 'DELETE'
    });
  },

  getAllAccountsAdmin() {
    return this.request('/admin/accounts');
  },

  createAccountAdmin(accountData) {
    return this.request('/admin/accounts', {
      method: 'POST',
      body: accountData
    });
  },

  closeAccountAdmin(accountNumber) {
    return this.request(`/admin/accounts/${accountNumber}/close`, {
      method: 'PUT'
    });
  },

  approveLoanAdmin(loanId) {
    return this.request(`/admin/loans/${loanId}/approve`, {
      method: 'PUT'
    });
  },

  rejectLoanAdmin(loanId) {
    return this.request(`/admin/loans/${loanId}/reject`, {
      method: 'PUT'
    });
  },

  /* ==========================================================================
     Bank Desk Endpoints (/api/bank)
     ========================================================================== */
  createCustomerBank(customerData) {
    return this.request('/bank/customers', {
      method: 'POST',
      body: customerData
    });
  },

  updateCustomerBank(id, customerData) {
    return this.request(`/bank/customers/${id}`, {
      method: 'PUT',
      body: customerData
    });
  },

  openAccountBank(accountData) {
    return this.request('/bank/accounts', {
      method: 'POST',
      body: accountData
    });
  },

  getPendingLoansBank() {
    return this.request('/bank/loans/pending');
  },

  viewAllTransactionsBank() {
    return this.request('/bank/transactions');
  },

  /* ==========================================================================
     Transaction Operations (/api/transactions)
     ========================================================================== */
  deposit(accountNumber, amount, description) {
    const params = new URLSearchParams({ accountNumber, amount, description });
    return this.request(`/transactions/deposit?${params.toString()}`, {
      method: 'POST'
    });
  },

  withdraw(accountNumber, amount, description) {
    const params = new URLSearchParams({ accountNumber, amount, description });
    return this.request(`/transactions/withdraw?${params.toString()}`, {
      method: 'POST'
    });
  },

  transfer(fromAccountNumber, toAccountNumber, amount, description) {
    const params = new URLSearchParams({ fromAccountNumber, toAccountNumber, amount, description });
    return this.request(`/transactions/transfer?${params.toString()}`, {
      method: 'POST'
    });
  },

  getMiniStatement(accountNumber) {
    return this.request(`/transactions/statement/${accountNumber}`);
  },

  getTransactionHistory(accountNumber) {
    return this.request(`/transactions/history/${accountNumber}`);
  },

  /* ==========================================================================
     Account & Loan Operations (/api/accounts, /api/loans)
     ========================================================================== */
  getAccountByNumber(accountNumber) {
    return this.request(`/accounts/${accountNumber}`);
  },

  getLoanStatus(loanId) {
    return this.request(`/loans/${loanId}/status`);
  },

  calculateEMI(principal, rate, durationMonths) {
    const params = new URLSearchParams({ principal, rate, durationMonths });
    return this.request(`/loans/emi-calculator?${params.toString()}`);
  },

  changeAccountStatus(accountNumber, status) {
    const params = new URLSearchParams({ status });
    return this.request(`/accounts/${accountNumber}/status?${params.toString()}`, {
      method: 'PUT'
    });
  },

  getAccountsByCustomerId(customerId) {
    return this.request(`/accounts/customer/${customerId}`);
  },

  getLoansByCustomerId(customerId) {
    return this.request(`/loans/customer/${customerId}`);
  },

  getCustomerDetailsBank(customerId) {
    return this.request(`/bank/customers/${customerId}`);
  }
};

window.API = API;


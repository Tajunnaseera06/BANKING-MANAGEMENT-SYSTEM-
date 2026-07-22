/**
 * Apex Banking Management System - Main Application Logic & Router
 */

document.addEventListener('DOMContentLoaded', () => {
  App.init();
});

const App = {
  state: {
    user: null,
    customerProfile: null,
    customerAccounts: [],
    customerLoans: [],
    customerTransactions: [],
    adminStats: null,
    adminCustomers: [],
    adminAccounts: [],
    adminLoans: [],
    adminReports: []
  },

  init() {
    this.bindEvents();
    this.initTheme();
    this.checkSession();
  },

  /* ==========================================================================
     Toast Notifications
     ========================================================================== */
  showToast(message, type = 'info') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;

    let iconClass = 'fa-info-circle';
    if (type === 'success') iconClass = 'fa-circle-check';
    if (type === 'error') iconClass = 'fa-circle-exclamation';
    if (type === 'warning') iconClass = 'fa-triangle-exclamation';

    toast.innerHTML = `
      <i class="fa-solid ${iconClass} toast-icon"></i>
      <span class="toast-message">${message}</span>
    `;

    container.appendChild(toast);

    setTimeout(() => {
      toast.style.opacity = '0';
      toast.style.transform = 'translateX(100%)';
      toast.style.transition = 'all 0.3s ease';
      setTimeout(() => toast.remove(), 300);
    }, 4000);
  },

  /* ==========================================================================
     Theme Controller
     ========================================================================== */
  initTheme() {
    const savedTheme = localStorage.getItem('bms_theme') || 'dark';
    document.documentElement.setAttribute('data-theme', savedTheme);
    this.updateThemeIcon(savedTheme);
  },

  toggleTheme() {
    const current = document.documentElement.getAttribute('data-theme');
    const next = current === 'dark' ? 'light' : 'dark';
    document.documentElement.setAttribute('data-theme', next);
    localStorage.setItem('bms_theme', next);
    this.updateThemeIcon(next);
  },

  updateThemeIcon(theme) {
    const btn = document.getElementById('theme-toggle-btn');
    if (btn) {
      btn.innerHTML = theme === 'dark'
        ? '<i class="fa-solid fa-sun"></i>'
        : '<i class="fa-solid fa-moon"></i>';
    }
  },

  /* ==========================================================================
     Modal System
     ========================================================================== */
  openModal(modalId) {
    const backdrop = document.getElementById('modal-backdrop');
    const modal = document.getElementById(modalId);
    if (backdrop && modal) {
      backdrop.classList.remove('hidden');
      modal.classList.remove('hidden');
    }
  },

  closeAllModals() {
    const backdrop = document.getElementById('modal-backdrop');
    if (backdrop) backdrop.classList.add('hidden');

    const modals = document.querySelectorAll('.modal-card');
    modals.forEach(m => m.classList.add('hidden'));
  },

  /* ==========================================================================
     Routing & View Controller
     ========================================================================== */
  switchSection(sectionId) {
    document.querySelectorAll('.view-section').forEach(sec => {
      sec.classList.remove('active');
      sec.classList.add('hidden');
    });
    const target = document.getElementById(sectionId);
    if (target) {
      target.classList.remove('hidden');
      target.classList.add('active');
    }

    // Toggle nav elements
    const logoutBtn = document.getElementById('auth-logout-btn');
    const userBadge = document.getElementById('user-badge');

    if (sectionId === 'auth-section') {
      logoutBtn.classList.add('hidden');
      userBadge.classList.add('hidden');
    } else {
      logoutBtn.classList.remove('hidden');
      userBadge.classList.remove('hidden');
    }
  },

  switchTab(sidebarSelector, targetContentId) {
    const sidebar = document.querySelector(sidebarSelector);
    if (!sidebar) return;

    sidebar.querySelectorAll('.menu-item').forEach(item => {
      item.classList.remove('active');
      if (item.getAttribute('data-view') === targetContentId) {
        item.classList.add('active');
      }
    });

    const parentContent = sidebar.closest('.portal-layout').querySelector('.portal-content');
    if (parentContent) {
      parentContent.querySelectorAll('.portal-tab-content').forEach(tab => {
        tab.classList.remove('active');
        tab.classList.add('hidden');
      });
      const target = document.getElementById(targetContentId);
      if (target) {
        target.classList.remove('hidden');
        target.classList.add('active');
      }
    }
  },

  /* ==========================================================================
     Session & Auth Management
     ========================================================================== */
  checkSession() {
    const user = API.getUser();
    const token = API.getToken();

    if (token && user) {
      this.state.user = user;
      this.updateUserBadge(user);

      if (user.role === 'ADMIN' || user.role === 'ROLE_ADMIN') {
        this.switchSection('admin-portal');
        this.loadAdminData();
      } else {
        this.switchSection('customer-portal');
        this.loadCustomerData();
      }
    } else {
      this.switchSection('auth-section');
    }
  },

  updateUserBadge(user) {
    document.getElementById('display-username').textContent = user.username || 'User';
    document.getElementById('display-role').textContent = (user.role || 'CUSTOMER').replace('ROLE_', '');
    document.getElementById('user-avatar').textContent = (user.username || 'U').charAt(0).toUpperCase();
  },

  handleLogout() {
    API.clearSession();
    this.state.user = null;
    this.showToast('Logged out successfully', 'info');
    this.switchSection('auth-section');
  },

  /* ==========================================================================
     Event Binding
     ========================================================================== */
  bindEvents() {
    // Theme toggle
    document.getElementById('theme-toggle-btn').addEventListener('click', () => this.toggleTheme());

    // Logout
    document.getElementById('auth-logout-btn').addEventListener('click', () => this.handleLogout());
    document.getElementById('nav-brand').addEventListener('click', () => this.checkSession());

    // Auth Form Tabs (Customer vs Admin Login)
    document.querySelectorAll('.auth-tab').forEach(tab => {
      tab.addEventListener('click', (e) => {
        document.querySelectorAll('.auth-tab').forEach(t => t.classList.remove('active'));
        document.querySelectorAll('.auth-form').forEach(f => f.classList.remove('active'));

        e.target.classList.add('active');
        const formId = e.target.getAttribute('data-tab') === 'customer-login'
          ? 'customer-login-form'
          : 'admin-login-form';
        document.getElementById(formId).classList.add('active');
      });
    });

    // Customer Login Submit
    document.getElementById('customer-login-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const username = document.getElementById('cust-username').value.trim();
      const password = document.getElementById('cust-password').value;
      try {
        const res = await API.loginCustomer(username, password);
        API.setToken(res.token);
        const user = { username: res.username || username, role: res.role || 'CUSTOMER' };
        API.setUser(user);
        this.state.user = user;
        this.updateUserBadge(user);
        this.showToast('Customer Login Successful!', 'success');
        this.switchSection('customer-portal');
        this.loadCustomerData();
      } catch (err) {
        this.showToast(err.message, 'error');
      }
    });

    // Admin Login Submit
    document.getElementById('admin-login-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const username = document.getElementById('admin-username').value.trim();
      const password = document.getElementById('admin-password').value;
      try {
        const res = await API.loginAdmin(username, password);
        API.setToken(res.token);
        const user = { username: res.username || username, role: res.role || 'ADMIN' };
        API.setUser(user);
        this.state.user = user;
        this.updateUserBadge(user);
        this.showToast('Admin Authentication Successful!', 'success');
        this.switchSection('admin-portal');
        this.loadAdminData();
      } catch (err) {
        this.showToast(err.message, 'error');
      }
    });

    // Open Registration Modals
    document.getElementById('show-register-cust-btn').addEventListener('click', (e) => {
      e.preventDefault();
      this.openModal('modal-register-cust');
    });

    document.getElementById('show-register-admin-btn').addEventListener('click', (e) => {
      e.preventDefault();
      this.openModal('modal-register-admin');
    });

    // Register Customer Form Submit
    document.getElementById('register-cust-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const dto = {
        firstName: document.getElementById('reg-firstname').value.trim(),
        lastName: document.getElementById('reg-lastname').value.trim(),
        phone: document.getElementById('reg-phone').value.trim(),
        address: document.getElementById('reg-address').value.trim(),
        user: {
          username: document.getElementById('reg-username').value.trim(),
          password: document.getElementById('reg-password').value,
          email: document.getElementById('reg-email').value.trim(),
          role: 'CUSTOMER'
        }
      };
      try {
        await API.registerCustomer(dto);
        this.showToast('Customer Registration Successful! Please login.', 'success');
        this.closeAllModals();
        e.target.reset();
      } catch (err) {
        this.showToast(err.message, 'error');
      }
    });

    // Register Admin Form Submit
    document.getElementById('register-admin-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const dto = {
        name: document.getElementById('reg-admin-name').value.trim(),
        user: {
          username: document.getElementById('reg-admin-username').value.trim(),
          password: document.getElementById('reg-admin-password').value,
          email: document.getElementById('reg-admin-email').value.trim(),
          role: 'ADMIN'
        }
      };
      try {
        await API.registerAdmin(dto);
        this.showToast('Admin Account Registered! Please login.', 'success');
        this.closeAllModals();
        e.target.reset();
      } catch (err) {
        this.showToast(err.message, 'error');
      }
    });

    // Modal Close Triggers
    document.querySelectorAll('.modal-close-btn, .modal-cancel-btn').forEach(btn => {
      btn.addEventListener('click', () => this.closeAllModals());
    });
    document.getElementById('modal-backdrop').addEventListener('click', (e) => {
      if (e.target.id === 'modal-backdrop') this.closeAllModals();
    });

    // Customer Sidebar Navigation
    document.querySelectorAll('#customer-portal .sidebar .menu-item').forEach(item => {
      item.addEventListener('click', (e) => {
        const targetView = item.getAttribute('data-view');
        this.switchTab('#customer-portal .sidebar', targetView);
      });
    });

    // Admin Sidebar Navigation
    document.querySelectorAll('#admin-portal .sidebar .menu-item').forEach(item => {
      item.addEventListener('click', (e) => {
        const targetView = item.getAttribute('data-view');
        this.switchTab('#admin-portal .sidebar', targetView);
      });
    });

    // Customer Quick Action Modals
    document.getElementById('cust-deposit-btn').addEventListener('click', () => this.prepareDepositModal());
    document.getElementById('cust-withdraw-btn').addEventListener('click', () => this.prepareWithdrawModal());
    document.getElementById('cust-transfer-btn').addEventListener('click', () => this.prepareTransferModal());
    document.getElementById('quick-transfer-btn').addEventListener('click', () => this.prepareTransferModal());
    document.getElementById('view-all-accounts-btn').addEventListener('click', () => this.switchTab('#customer-portal .sidebar', 'cust-accounts'));
    document.getElementById('view-all-txns-btn').addEventListener('click', () => this.switchTab('#customer-portal .sidebar', 'cust-transactions'));
    document.getElementById('apply-loan-btn').addEventListener('click', () => this.openModal('modal-apply-loan'));

    // Transaction Modals Submit
    document.getElementById('deposit-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const acc = document.getElementById('deposit-account-select').value;
      const amt = parseFloat(document.getElementById('deposit-amount').value);
      const desc = document.getElementById('deposit-desc').value.trim();
      try {
        await API.deposit(acc, amt, desc);
        this.showToast(`Successfully deposited $${amt.toFixed(2)}`, 'success');
        this.closeAllModals();
        e.target.reset();
        this.loadCustomerData();
      } catch (err) {
        this.showToast(err.message, 'error');
      }
    });

    document.getElementById('withdraw-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const acc = document.getElementById('withdraw-account-select').value;
      const amt = parseFloat(document.getElementById('withdraw-amount').value);
      const desc = document.getElementById('withdraw-desc').value.trim();
      try {
        await API.withdraw(acc, amt, desc);
        this.showToast(`Successfully withdrew $${amt.toFixed(2)}`, 'success');
        this.closeAllModals();
        e.target.reset();
        this.loadCustomerData();
      } catch (err) {
        this.showToast(err.message, 'error');
      }
    });

    document.getElementById('transfer-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const fromAcc = document.getElementById('transfer-from-select').value;
      const toAcc = document.getElementById('transfer-to-acc').value.trim();
      const amt = parseFloat(document.getElementById('transfer-amount').value);
      const desc = document.getElementById('transfer-desc').value.trim();
      try {
        await API.transfer(fromAcc, toAcc, amt, desc);
        this.showToast(`Successfully transferred $${amt.toFixed(2)} to ${toAcc}`, 'success');
        this.closeAllModals();
        e.target.reset();
        this.loadCustomerData();
      } catch (err) {
        this.showToast(err.message, 'error');
      }
    });

    // Apply Loan Form Submit
    document.getElementById('apply-loan-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      if (!this.state.customerProfile) {
        try {
          this.state.customerProfile = await API.getCustomerProfile();
        } catch (_) {}
      }
      const customerId = (this.state.customerProfile && this.state.customerProfile.customerId)
        ? this.state.customerProfile.customerId
        : 'CUST_PENDING';

      const loanData = {
        loanType: document.getElementById('loan-type').value,
        amount: parseFloat(document.getElementById('loan-amount').value),
        durationMonths: parseInt(document.getElementById('loan-duration').value, 10),
        customerId
      };
      try {
        await API.applyCustomerLoan(loanData);
        this.showToast('Loan application submitted successfully!', 'success');
        this.closeAllModals();
        e.target.reset();
        this.loadCustomerData();
      } catch (err) {
        this.showToast(err.message, 'error');
      }
    });

    // EMI Calculator
    document.getElementById('emi-calc-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const p = parseFloat(document.getElementById('emi-principal').value);
      const r = parseFloat(document.getElementById('emi-rate').value);
      const n = parseInt(document.getElementById('emi-tenure').value, 10);

      try {
        let emi = await API.calculateEMI(p, r, n);
        if (typeof emi !== 'number' || isNaN(emi)) {
          // Client calculation fallback
          const monthlyRate = r / 12 / 100;
          emi = (p * monthlyRate * Math.pow(1 + monthlyRate, n)) / (Math.pow(1 + monthlyRate, n) - 1);
        }

        const totalPayable = emi * n;
        const totalInterest = totalPayable - p;

        document.getElementById('emi-output').textContent = `$${emi.toFixed(2)}`;
        document.getElementById('emi-breakdown-principal').textContent = `$${p.toLocaleString()}`;
        document.getElementById('emi-breakdown-interest').textContent = `$${totalInterest.toFixed(2)}`;
        document.getElementById('emi-breakdown-total').textContent = `$${totalPayable.toFixed(2)}`;

        document.getElementById('emi-result-box').classList.remove('hidden');
      } catch (err) {
        this.showToast('Calculation failed', 'error');
      }
    });

    // Edit Profile Modal Trigger
    document.getElementById('edit-profile-btn').addEventListener('click', () => {
      if (this.state.customerProfile) {
        const p = this.state.customerProfile;
        document.getElementById('edit-cust-db-id').value = p.id;
        document.getElementById('edit-cust-cid').value = p.customerId;
        document.getElementById('edit-firstname').value = p.firstName || '';
        document.getElementById('edit-lastname').value = p.lastName || '';
        document.getElementById('edit-phone').value = p.phone || '';
        document.getElementById('edit-address').value = p.address || '';
        this.openModal('modal-edit-customer');
      }
    });

    // Edit Profile Form Submit
    document.getElementById('edit-customer-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const dbId = document.getElementById('edit-cust-db-id').value;
      const dto = {
        firstName: document.getElementById('edit-firstname').value.trim(),
        lastName: document.getElementById('edit-lastname').value.trim(),
        phone: document.getElementById('edit-phone').value.trim(),
        address: document.getElementById('edit-address').value.trim(),
      };

      try {
        if (this.state.user.role === 'ADMIN' || this.state.user.role === 'ROLE_ADMIN') {
          await API.updateCustomerAdmin(dbId, dto);
        } else {
          await API.updateCustomerProfile(dto);
        }
        this.showToast('Profile updated successfully!', 'success');
        this.closeAllModals();
        if (this.state.user.role === 'ADMIN' || this.state.user.role === 'ROLE_ADMIN') {
          this.loadAdminCustomers();
        } else {
          this.loadCustomerData();
        }
      } catch (err) {
        this.showToast(err.message, 'error');
      }
    });

    // Customer Transaction Filters & Export
    const custSearch = document.getElementById('cust-txn-search');
    if (custSearch) custSearch.addEventListener('input', () => this.renderCustomerTransactions());
    const custTypeFilter = document.getElementById('cust-txn-type-filter');
    if (custTypeFilter) custTypeFilter.addEventListener('change', () => this.renderCustomerTransactions());
    const custDateFilter = document.getElementById('cust-txn-date-filter');
    if (custDateFilter) custDateFilter.addEventListener('change', () => this.renderCustomerTransactions());
    const custAccSelect = document.getElementById('cust-history-account-select');
    if (custAccSelect) custAccSelect.addEventListener('change', () => this.onAccountHistorySelectChange());
    const custExportBtn = document.getElementById('cust-export-csv-btn');
    if (custExportBtn) custExportBtn.addEventListener('click', () => this.exportCustomerCSV());
    const printStmtBtn = document.getElementById('print-stmt-btn');
    if (printStmtBtn) printStmtBtn.addEventListener('click', () => window.print());

    // 1. Customer Profile Self-Service: Delete & Create
    const deleteProfBtn = document.getElementById('delete-profile-btn');
    if (deleteProfBtn) {
      deleteProfBtn.addEventListener('click', () => this.openModal('modal-delete-profile'));
    }

    const confirmDeleteBtn = document.getElementById('confirm-delete-profile-btn');
    if (confirmDeleteBtn) {
      confirmDeleteBtn.addEventListener('click', async () => {
        try {
          await API.deleteCustomerProfile();
          this.showToast('Profile deleted successfully.', 'info');
          this.closeAllModals();
          API.clearSession();
          this.switchSection('auth-section');
        } catch (err) {
          this.showToast(err.message, 'error');
        }
      });
    }

    const createProfPromptBtn = document.getElementById('create-profile-prompt-btn');
    if (createProfPromptBtn) {
      createProfPromptBtn.addEventListener('click', () => this.openModal('modal-create-profile'));
    }

    const createProfForm = document.getElementById('create-profile-form');
    if (createProfForm) {
      createProfForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const dto = {
          firstName: document.getElementById('create-prof-firstname').value.trim(),
          lastName: document.getElementById('create-prof-lastname').value.trim(),
          phone: document.getElementById('create-prof-phone').value.trim(),
          address: document.getElementById('create-prof-address').value.trim()
        };
        try {
          await API.createCustomerProfile(dto);
          this.showToast('Customer Profile Created Successfully!', 'success');
          this.closeAllModals();
          e.target.reset();
          this.loadCustomerData();
        } catch (err) {
          this.showToast(err.message, 'error');
        }
      });
    }

    // 2. Single Account Lookup
    const lookupBtns = [document.getElementById('cust-lookup-account-btn'), document.getElementById('admin-lookup-account-btn')];
    lookupBtns.forEach(btn => {
      if (btn) btn.addEventListener('click', () => {
        document.getElementById('lookup-acc-input').value = '';
        document.getElementById('lookup-acc-result').classList.add('hidden');
        this.openModal('modal-account-lookup');
      });
    });

    const accountLookupForm = document.getElementById('account-lookup-form');
    if (accountLookupForm) {
      accountLookupForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const accNum = document.getElementById('lookup-acc-input').value.trim();
        try {
          const acc = await API.getAccountByNumber(accNum);
          document.getElementById('lookup-result-number').textContent = acc.accountNumber;
          document.getElementById('lookup-result-type').textContent = acc.accountType || 'ACCOUNT';
          document.getElementById('lookup-result-cust-id').textContent = acc.customerId || '-';
          document.getElementById('lookup-result-balance').textContent = `$${(acc.balance || 0).toFixed(2)}`;
          const statusBadge = document.getElementById('lookup-result-status');
          statusBadge.textContent = acc.status || 'ACTIVE';
          statusBadge.className = `badge badge-${(acc.status || 'ACTIVE').toLowerCase()}`;
          document.getElementById('lookup-acc-result').classList.remove('hidden');
        } catch (err) {
          this.showToast(err.message || 'Account not found', 'error');
        }
      });
    }

    // 3. Check Loan Status
    const checkLoanStatusForm = document.getElementById('check-loan-status-form');
    if (checkLoanStatusForm) {
      checkLoanStatusForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const loanId = document.getElementById('loan-status-id-input').value.trim();
        try {
          const status = await API.getLoanStatus(loanId);
          document.getElementById('loan-status-target-id').textContent = loanId;
          const statusStr = typeof status === 'string' ? status : (status.status || 'UNKNOWN');
          const badge = document.getElementById('loan-status-badge');
          badge.textContent = statusStr;
          badge.className = `badge badge-${statusStr.toLowerCase()}`;
          document.getElementById('loan-status-result-box').classList.remove('hidden');
        } catch (err) {
          this.showToast(err.message || 'Loan ID not found', 'error');
        }
      });
    }

    // 5. Bank Desk Operations
    const bankDeskCustBtn = document.getElementById('bankdesk-create-cust-btn');
    if (bankDeskCustBtn) {
      bankDeskCustBtn.addEventListener('click', () => {
        document.getElementById('bankdesk-cust-id').value = '';
        document.getElementById('bank-desk-cust-form').reset();
        this.openModal('modal-bank-desk-cust');
      });
    }

    const bankDeskAccBtn = document.getElementById('bankdesk-open-acc-btn');
    if (bankDeskAccBtn) {
      bankDeskAccBtn.addEventListener('click', () => {
        document.getElementById('bank-desk-acc-form').reset();
        this.openModal('modal-bank-desk-acc');
      });
    }

    const bankDeskCustForm = document.getElementById('bank-desk-cust-form');
    if (bankDeskCustForm) {
      bankDeskCustForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const email = document.getElementById('bankdesk-email').value.trim();
        let username = email.split('@')[0].replace(/[^a-zA-Z0-9]/g, '');
        if (username.length < 3) username = (username + 'user').substring(0, 8);

        const dto = {
          firstName: document.getElementById('bankdesk-firstname').value.trim(),
          lastName: document.getElementById('bankdesk-lastname').value.trim(),
          phone: document.getElementById('bankdesk-phone').value.trim(),
          address: document.getElementById('bankdesk-address').value.trim(),
          user: {
            username: username,
            email: email,
            role: 'CUSTOMER'
          }
        };

        try {
          if (custDbId) {
            await API.updateCustomerBank(custDbId, dto);
            this.showToast('Customer Updated via Bank Desk!', 'success');
          } else {
            await API.createCustomerBank(dto);
            this.showToast('Customer Onboarded via Bank Desk!', 'success');
          }
          this.closeAllModals();
          e.target.reset();
          this.loadAdminData();
        } catch (err) {
          this.showToast(err.message, 'error');
        }
      });
    }

    const bankDeskAccForm = document.getElementById('bank-desk-acc-form');
    if (bankDeskAccForm) {
      bankDeskAccForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const dto = {
          customerId: document.getElementById('bankdesk-acc-cust-id').value.trim(),
          accountType: document.getElementById('bankdesk-acc-type').value,
          balance: parseFloat(document.getElementById('bankdesk-acc-balance').value)
        };
        try {
          await API.openAccountBank(dto);
          this.showToast('Bank Account Opened via Bank Desk!', 'success');
          this.closeAllModals();
          e.target.reset();
          this.loadAdminData();
        } catch (err) {
          this.showToast(err.message, 'error');
        }
      });
    }

    // Admin Dashboard Shortcut buttons
    document.getElementById('go-to-loan-approvals').addEventListener('click', () => this.switchTab('#admin-portal .sidebar', 'admin-loans'));
    document.getElementById('go-to-cust-dir').addEventListener('click', () => this.switchTab('#admin-portal .sidebar', 'admin-customers'));
    document.getElementById('admin-onboard-cust-btn').addEventListener('click', () => this.openModal('modal-register-cust'));
    document.getElementById('admin-add-cust-btn').addEventListener('click', () => this.openModal('modal-register-cust'));
    document.getElementById('admin-open-acc-btn').addEventListener('click', () => this.openModal('modal-open-account'));
    document.getElementById('admin-create-account-btn').addEventListener('click', () => this.openModal('modal-open-account'));

    // Admin Open Account Submit
    document.getElementById('open-account-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const dto = {
        customerId: document.getElementById('acc-customer-id').value.trim(),
        accountType: document.getElementById('acc-type').value,
        balance: parseFloat(document.getElementById('acc-initial-balance').value)
      };
      try {
        await API.createAccountAdmin(dto);
        this.showToast('Bank Account Opened Successfully!', 'success');
        this.closeAllModals();
        e.target.reset();
        this.loadAdminAccounts();
      } catch (err) {
        this.showToast(err.message, 'error');
      }
    });

    // Admin Account Status Form Submit
    const statusForm = document.getElementById('account-status-form');
    if (statusForm) {
      statusForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const accNum = document.getElementById('status-target-acc-num').value;
        const newStatus = document.getElementById('status-select').value;
        try {
          await API.changeAccountStatus(accNum, newStatus);
          this.showToast(`Account ${accNum} status updated to ${newStatus}`, 'success');
          this.closeAllModals();
          this.loadAdminAccounts();
        } catch (err) {
          this.showToast(err.message, 'error');
        }
      });
    }

    // Admin Search Filters
    document.getElementById('admin-cust-search').addEventListener('input', () => this.renderAdminCustomers());
    document.getElementById('admin-acc-search').addEventListener('input', () => this.renderAdminAccounts());
    document.getElementById('admin-reports-search').addEventListener('input', () => this.renderAdminReports());

    // CSV Export
    document.getElementById('export-csv-btn').addEventListener('click', () => this.exportReportsCSV());

    // Session Expired Event
    window.addEventListener('session-expired', () => {
      this.showToast('Session expired. Please sign in again.', 'warning');
      this.switchSection('auth-section');
    });
  },

  /* ==========================================================================
     Customer Data Loader & Renderers
     ========================================================================== */
  async loadCustomerData() {
    try {
      const [profile, accounts, loans, txns] = await Promise.allSettled([
        API.getCustomerProfile(),
        API.getCustomerAccounts(),
        API.getCustomerLoans(),
        API.getCustomerTransactions()
      ]);

      if (profile.status === 'fulfilled' && profile.value) {
        this.state.customerProfile = profile.value;
      } else {
        this.state.customerProfile = null;
      }

      if (accounts.status === 'fulfilled') this.state.customerAccounts = accounts.value || [];
      if (loans.status === 'fulfilled') this.state.customerLoans = loans.value || [];
      if (txns.status === 'fulfilled') this.state.customerTransactions = txns.value || [];

      try { this.renderCustomerDashboard(); } catch (err) { console.error('Error rendering dashboard:', err); }
      try { this.renderFinancialAnalytics(); } catch (err) { console.error('Error rendering financial analytics:', err); }
      try { this.renderQuickBeneficiaries(); } catch (err) { console.error('Error rendering quick beneficiaries:', err); }
      try { await this.renderActiveLoanTracker(); } catch (err) { console.error('Error rendering active loan tracker:', err); }
      try { this.renderCustomerAccounts(); } catch (err) { console.error('Error rendering customer accounts:', err); }
      try { this.renderCustomerTransactions(); } catch (err) { console.error('Error rendering customer transactions:', err); }
      try { this.renderCustomerLoans(); } catch (err) { console.error('Error rendering customer loans:', err); }
      try { this.renderCustomerProfile(); } catch (err) { console.error('Error rendering customer profile:', err); }
    } catch (err) {
      console.error(err);
    }
  },

  renderCustomerDashboard() {
    const prof = this.state.customerProfile;
    const name = prof ? `${prof.firstName} ${prof.lastName}` : (this.state.user ? this.state.user.username : 'Customer');
    document.getElementById('welcome-cust-name').textContent = name;

    // Net balance calculation
    const totalBal = this.state.customerAccounts.reduce((sum, acc) => sum + (acc.balance || 0), 0);
    document.getElementById('cust-total-balance').textContent = `$${totalBal.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
    document.getElementById('cust-account-count').textContent = this.state.customerAccounts.length;
    document.getElementById('cust-loans-count').textContent = this.state.customerLoans.length;

    // Accounts summary list
    const accList = document.getElementById('dashboard-accounts-list');
    if (this.state.customerAccounts.length === 0) {
      accList.innerHTML = '<p class="text-muted">No accounts found. Request an account from administration.</p>';
    } else {
      accList.innerHTML = this.state.customerAccounts.map(acc => `
        <div class="acc-summary-item" style="display: flex; justify-content: space-between; align-items: center; padding: 12px; border-bottom: 1px solid var(--border-color);">
          <div>
            <strong style="font-family: monospace;">${acc.accountNumber}</strong>
            <span class="badge ${acc.accountType === 'SAVINGS' ? 'badge-active' : 'badge-pending'}" style="margin-left: 8px;">${acc.accountType}</span>
          </div>
          <div>
            <span style="font-weight: 800; font-size: 1.1rem; color: var(--secondary);">$${(acc.balance || 0).toFixed(2)}</span>
          </div>
        </div>
      `).join('');
    }

    // Recent transactions summary
    const txnsList = document.getElementById('dashboard-txns-list');
    const recent = this.state.customerTransactions.slice(0, 5);
    if (recent.length === 0) {
      txnsList.innerHTML = '<p class="text-muted">No recent transactions recorded.</p>';
    } else {
      txnsList.innerHTML = recent.map(t => `
        <div class="txn-summary-item" style="display: flex; justify-content: space-between; align-items: center; padding: 10px 0; border-bottom: 1px solid var(--border-color);">
          <div>
            <span class="badge-${t.transactionType.toLowerCase()}">${t.transactionType}</span>
            <small style="color: var(--text-secondary); margin-left: 8px;">${t.description}</small>
          </div>
          <strong style="font-weight: 700;">$${t.amount.toFixed(2)}</strong>
        </div>
      `).join('');
    }
  },

  quickTransfer(destinationAccount) {
    this.prepareTransferModal();
    const toAccInput = document.getElementById('transfer-to-acc');
    if (toAccInput) {
      toAccInput.value = destinationAccount;
    }
  },

  renderFinancialAnalytics() {
    const inflowEl = document.getElementById('analytics-inflow');
    const outflowEl = document.getElementById('analytics-outflow');
    const netFlowEl = document.getElementById('analytics-net-flow');
    const ratioTextEl = document.getElementById('analytics-ratio-text');
    const healthBadge = document.getElementById('financial-health-badge');
    const inflowBar = document.getElementById('analytics-inflow-bar');
    const outflowBar = document.getElementById('analytics-outflow-bar');

    let inflow = 0;
    let outflow = 0;

    const txns = this.state.customerTransactions || [];
    txns.forEach(t => {
      const type = t.transactionType ? t.transactionType.toUpperCase() : '';
      const amount = parseFloat(t.amount) || 0;
      if (type === 'DEPOSIT') {
        inflow += amount;
      } else if (type === 'WITHDRAW' || type === 'WITHDRAWAL' || type === 'TRANSFER') {
        outflow += amount;
      }
    });

    const netFlow = inflow - outflow;
    const total = inflow + outflow;
    let inflowPercent = 50;
    let outflowPercent = 50;

    if (total > 0) {
      inflowPercent = Math.round((inflow / total) * 100);
      outflowPercent = 100 - inflowPercent;
    }

    let healthText = "Stable Health";
    let healthClass = "badge-pending";

    if (total === 0) {
      healthText = "No Activity";
      healthClass = "badge-pending";
    } else if (inflowPercent > 55) {
      healthText = "Excellent Health";
      healthClass = "badge-active";
    } else if (inflowPercent >= 45) {
      healthText = "Good Health";
      healthClass = "badge-active";
    } else {
      healthText = "Needs Attention";
      healthClass = "badge-rejected";
    }

    if (inflowEl) inflowEl.textContent = `$${inflow.toFixed(2)}`;
    if (outflowEl) outflowEl.textContent = `$${outflow.toFixed(2)}`;
    if (netFlowEl) {
      const sign = netFlow >= 0 ? '' : '-';
      netFlowEl.textContent = `${sign}$${Math.abs(netFlow).toFixed(2)}`;
    }
    if (ratioTextEl) ratioTextEl.textContent = `${inflowPercent}% Inflow / ${outflowPercent}% Outflow`;

    if (inflowBar) inflowBar.style.width = `${inflowPercent}%`;
    if (outflowBar) outflowBar.style.width = `${outflowPercent}%`;

    if (healthBadge) {
      healthBadge.textContent = healthText;
      healthBadge.className = `badge ${healthClass}`;
    }
  },

  renderQuickBeneficiaries() {
    const listContainer = document.getElementById('quick-beneficiaries-list');
    if (!listContainer) return;

    const txns = this.state.customerTransactions || [];
    const transferTxns = txns.filter(t => t.transactionType === 'TRANSFER' && t.destinationAccountNumber);
    
    const destAccounts = [...new Set(transferTxns.map(t => t.destinationAccountNumber))];

    const wrapper = document.getElementById('beneficiary-wrapper');
    if (destAccounts.length === 0) {
      if (wrapper) wrapper.classList.add('hidden');
      listContainer.innerHTML = '<p class="text-muted" style="font-size: 0.85rem; padding: 4px 0;">No recent transfer beneficiaries found.</p>';
      return;
    }

    if (wrapper) wrapper.classList.remove('hidden');

    listContainer.innerHTML = destAccounts.map(acc => {
      return `
        <div class="beneficiary-chip" onclick="App.quickTransfer('${acc}')">
          <div class="beneficiary-avatar">B</div>
          <span>${acc}</span>
        </div>
      `;
    }).join('');
  },

  async renderActiveLoanTracker() {
    const banner = document.getElementById('cust-active-loan-banner');
    if (!banner) return;

    const loans = this.state.customerLoans || [];
    const approvedLoans = loans
      .filter(l => l.status === 'APPROVED')
      .sort((a, b) => {
        const timeA = a.appliedDate ? new Date(a.appliedDate).getTime() : 0;
        const timeB = b.appliedDate ? new Date(b.appliedDate).getTime() : 0;
        return timeB - timeA;
      });

    if (approvedLoans.length === 0) {
      banner.classList.add('hidden');
      return;
    }

    banner.classList.remove('hidden');
    const activeLoan = approvedLoans[0];

    const amountEl = document.getElementById('active-loan-amount');
    const emiEl = document.getElementById('active-loan-emi');
    const tenureEl = document.getElementById('active-loan-tenure');
    const typeTagEl = document.getElementById('active-loan-type-tag');

    if (amountEl) amountEl.textContent = `$${(activeLoan.amount || 0).toLocaleString(undefined, { minimumFractionDigits: 2 })}`;
    if (tenureEl) tenureEl.textContent = `${activeLoan.durationMonths || 0} Months`;
    if (typeTagEl) typeTagEl.textContent = `${activeLoan.loanType || 'LOAN'}`;

    const principal = activeLoan.amount || 0;
    const rate = activeLoan.interestRate || 0;
    const duration = activeLoan.durationMonths || 1;

    let emi = 0;
    try {
      emi = await API.calculateEMI(principal, rate, duration);
    } catch (_) {}

    if (typeof emi !== 'number' || isNaN(emi) || emi === 0) {
      const monthlyRate = rate / 12 / 100;
      if (monthlyRate > 0) {
        emi = (principal * monthlyRate * Math.pow(1 + monthlyRate, duration)) / (Math.pow(1 + monthlyRate, duration) - 1);
      } else {
        emi = principal / duration;
      }
    }

    if (emiEl) emiEl.textContent = `$${emi.toFixed(2)}`;

    const payEmiBtn = document.getElementById('pay-emi-quick-btn');
    if (payEmiBtn) {
      const newPayEmiBtn = payEmiBtn.cloneNode(true);
      payEmiBtn.parentNode.replaceChild(newPayEmiBtn, payEmiBtn);
      newPayEmiBtn.addEventListener('click', () => {
        this.prepareTransferModal();
        const amtInput = document.getElementById('transfer-amount');
        if (amtInput) amtInput.value = emi.toFixed(2);
        const descInput = document.getElementById('transfer-desc');
        const loanIdStr = activeLoan.loanId || ('LOAN-' + activeLoan.id);
        if (descInput) descInput.value = `EMI Payment for Loan ${loanIdStr}`;
        const toAccInput = document.getElementById('transfer-to-acc');
        if (toAccInput) toAccInput.value = loanIdStr;
      });
    }
  },

  renderCustomerLoans() {
    const tbody = document.getElementById('cust-loans-table-body');
    if (!tbody) return;

    const loans = this.state.customerLoans || [];
    if (loans.length === 0) {
      tbody.innerHTML = '<tr><td colspan="7" style="text-align: center; color: var(--text-muted); padding: 24px;">No loans applied yet.</td></tr>';
      return;
    }

    tbody.innerHTML = loans.map(l => {
      const loanIdStr = l.loanId || ('LOAN-' + l.id);
      const amountStr = `$${(l.amount || 0).toLocaleString(undefined, { minimumFractionDigits: 2 })}`;
      const rateStr = l.interestRate !== undefined ? `${l.interestRate}%` : '-';
      const durationStr = `${l.durationMonths || 0} Months`;
      const statusClass = (l.status || 'PENDING').toLowerCase();
      const statusBadge = `<span class="badge badge-${statusClass}">${l.status || 'PENDING'}</span>`;
      const dateStr = l.appliedDate ? new Date(l.appliedDate).toLocaleDateString() : '-';

      return `
        <tr>
          <td><strong style="font-family: monospace;">${loanIdStr}</strong></td>
          <td><span class="acc-type-chip">${l.loanType || 'LOAN'}</span></td>
          <td><strong>${amountStr}</strong></td>
          <td>${rateStr}</td>
          <td>${durationStr}</td>
          <td>${statusBadge}</td>
          <td>${dateStr}</td>
        </tr>
      `;
    }).join('');
  },

  renderCustomerAccounts() {
    // Populate History Account Select Dropdown
    const select = document.getElementById('cust-history-account-select');
    if (select) {
      const currentVal = select.value;
      select.innerHTML = '<option value="ALL">All My Accounts</option>' +
        this.state.customerAccounts.map(a => `<option value="${a.accountNumber}">${a.accountNumber} (${a.accountType})</option>`).join('');
      if (currentVal) select.value = currentVal;
    }

    const grid = document.getElementById('cust-accounts-grid');
    if (this.state.customerAccounts.length === 0) {
      grid.innerHTML = '<div class="card" style="grid-column: 1/-1; padding: 32px; text-align: center;"><p class="text-muted">No bank accounts linked to your profile yet.</p></div>';
      return;
    }

    grid.innerHTML = this.state.customerAccounts.map(acc => `
      <div class="bank-account-card">
        <div class="acc-card-top">
          <span class="acc-type-chip">${acc.accountType} ACCOUNT</span>
          <span class="badge badge-${(acc.status || 'ACTIVE').toLowerCase()}">${acc.status || 'ACTIVE'}</span>
        </div>

        <div class="acc-number">${acc.accountNumber}</div>

        <div class="acc-balance-group">
          <span class="acc-balance-label">Available Balance</span>
          <span class="acc-balance-val">$${(acc.balance || 0).toLocaleString(undefined, { minimumFractionDigits: 2 })}</span>
        </div>

        <div class="acc-card-footer">
          <button class="btn btn-sm btn-outline" onclick="App.viewStatement('${acc.accountNumber}')"><i class="fa-solid fa-file-invoice"></i> Statement</button>
        </div>
      </div>
    `).join('');
  },

  async onAccountHistorySelectChange() {
    const select = document.getElementById('cust-history-account-select');
    if (!select) return;
    const accNum = select.value;
    if (accNum !== 'ALL') {
      try {
        const history = await API.getTransactionHistory(accNum);
        this.renderCustomerTransactions(history);
        return;
      } catch (err) {
        this.showToast(err.message, 'error');
      }
    }
    this.renderCustomerTransactions();
  },

  renderCustomerTransactions(overrideTxns = null) {
    const tbody = document.getElementById('cust-txn-table-body');
    const search = (document.getElementById('cust-txn-search')?.value || '').toLowerCase();
    const typeFilter = document.getElementById('cust-txn-type-filter')?.value || 'ALL';
    const dateFilter = document.getElementById('cust-txn-date-filter')?.value || 'ALL';

    const now = Date.now();
    const daysMs = dateFilter !== 'ALL' ? parseInt(dateFilter, 10) * 24 * 60 * 60 * 1000 : null;

    const sourceList = overrideTxns || this.state.customerTransactions || [];

    let filtered = sourceList.filter(t => {
      const matchSearch = (t.transactionId && t.transactionId.toLowerCase().includes(search)) ||
        (t.description && t.description.toLowerCase().includes(search)) ||
        (t.sourceAccountNumber && t.sourceAccountNumber.toLowerCase().includes(search));
      const matchType = typeFilter === 'ALL' || t.transactionType === typeFilter;
      let matchDate = true;
      if (daysMs && t.timestamp) {
        const txnTime = new Date(t.timestamp).getTime();
        matchDate = (now - txnTime) <= daysMs;
      }
      return matchSearch && matchType && matchDate;
    });

    if (filtered.length === 0) {
      tbody.innerHTML = '<tr><td colspan="7" style="text-align: center; color: var(--text-muted); padding: 24px;">No matching transactions found.</td></tr>';
      return;
    }

    tbody.innerHTML = filtered.map(t => `
      <tr>
        <td><strong style="font-family: monospace;">${t.transactionId || ('TXN-' + t.id)}</strong></td>
        <td>${t.timestamp ? new Date(t.timestamp).toLocaleString() : 'Just now'}</td>
        <td><span class="badge-${t.transactionType.toLowerCase()}">${t.transactionType}</span></td>
        <td><code>${t.sourceAccountNumber}</code></td>
        <td><code>${t.destinationAccountNumber || '-'}</code></td>
        <td><strong style="color: ${t.transactionType === 'DEPOSIT' ? 'var(--secondary)' : 'var(--text-primary)'};">$${t.amount.toFixed(2)}</strong></td>
        <td>${t.description}</td>
      </tr>
    `).join('');
  },

  renderCustomerProfile() {
    const p = this.state.customerProfile;
    const profileCard = document.getElementById('cust-profile-card');
    const noProfileCard = document.getElementById('cust-no-profile-card');
    const editBtn = document.getElementById('edit-profile-btn');
    const deleteBtn = document.getElementById('delete-profile-btn');

    if (!p) {
      if (profileCard) profileCard.classList.add('hidden');
      if (noProfileCard) noProfileCard.classList.remove('hidden');
      if (editBtn) editBtn.classList.add('hidden');
      if (deleteBtn) deleteBtn.classList.add('hidden');
      return;
    }

    if (profileCard) profileCard.classList.remove('hidden');
    if (noProfileCard) noProfileCard.classList.add('hidden');
    if (editBtn) editBtn.classList.remove('hidden');
    if (deleteBtn) deleteBtn.classList.remove('hidden');

    document.getElementById('profile-full-name').textContent = `${p.firstName} ${p.lastName}`;
    document.getElementById('profile-cust-id').textContent = `CID: ${p.customerId || 'CUST-NEW'}`;
    document.getElementById('profile-avatar-lg').textContent = p.firstName ? p.firstName.charAt(0) : 'C';

    document.getElementById('profile-username').textContent = p.user ? p.user.username : (this.state.user ? this.state.user.username : '-');
    document.getElementById('profile-email').textContent = p.user ? p.user.email : '-';
    document.getElementById('profile-phone').textContent = p.phone || '-';
    document.getElementById('profile-address').textContent = p.address || '-';
  },

  prepareDepositModal() {
    const select = document.getElementById('deposit-account-select');
    select.innerHTML = this.state.customerAccounts.map(a => `<option value="${a.accountNumber}">${a.accountNumber} (${a.accountType} - Bal: $${a.balance.toFixed(2)})</option>`).join('');
    this.openModal('modal-deposit');
  },

  prepareWithdrawModal() {
    const select = document.getElementById('withdraw-account-select');
    select.innerHTML = this.state.customerAccounts.map(a => `<option value="${a.accountNumber}">${a.accountNumber} (${a.accountType} - Bal: $${a.balance.toFixed(2)})</option>`).join('');
    this.openModal('modal-withdraw');
  },

  prepareTransferModal() {
    const select = document.getElementById('transfer-from-select');
    select.innerHTML = this.state.customerAccounts.map(a => `<option value="${a.accountNumber}">${a.accountNumber} (${a.accountType} - Bal: $${a.balance.toFixed(2)})</option>`).join('');
    this.openModal('modal-transfer');
  },

  async viewStatement(accountNumber) {
    try {
      const txns = await API.getMiniStatement(accountNumber);
      document.getElementById('stmt-acc-num').textContent = accountNumber;
      const acc = this.state.customerAccounts.find(a => a.accountNumber === accountNumber);
      document.getElementById('stmt-acc-bal').textContent = acc ? `$${acc.balance.toFixed(2)}` : '-';

      const tbody = document.getElementById('stmt-table-body');
      if (txns.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" style="text-align:center; padding: 20px;">No transactions recorded.</td></tr>';
      } else {
        tbody.innerHTML = txns.map(t => `
          <tr>
            <td><code>${t.transactionId || ('TXN-' + t.id)}</code></td>
            <td>${t.timestamp ? new Date(t.timestamp).toLocaleDateString() : '-'}</td>
            <td><span class="badge-${t.transactionType.toLowerCase()}">${t.transactionType}</span></td>
            <td><code>${t.sourceAccountNumber}</code></td>
            <td><code>${t.destinationAccountNumber || '-'}</code></td>
            <td><strong>$${t.amount.toFixed(2)}</strong></td>
            <td>${t.description}</td>
          </tr>
        `).join('');
      }

      this.openModal('modal-statement');
    } catch (err) {
      this.showToast('Could not load account statement', 'error');
    }
  },

  /* ==========================================================================
     Admin Data Loader & Renderers
     ========================================================================== */
  async loadAdminData() {
    await Promise.allSettled([
      this.loadAdminDashboard(),
      this.loadAdminCustomers(),
      this.loadAdminAccounts(),
      this.loadAdminLoans(),
      this.loadAdminReports()
    ]);
    this.renderBankDesk();
    this.renderAdminCharts();
  },

  async loadAdminDashboard() {
    try {
      const stats = await API.getAdminDashboard();
      this.state.adminStats = stats;

      document.getElementById('kpi-total-customers').textContent = stats.totalCustomers || 0;
      document.getElementById('kpi-total-accounts').textContent = stats.totalAccounts || 0;
      document.getElementById('kpi-pending-loans').textContent = stats.pendingLoansCount || 0;
      const deposits = stats.totalDeposits !== undefined ? stats.totalDeposits : 0;
      document.getElementById('kpi-total-deposits').textContent = `$${deposits.toLocaleString(undefined, { minimumFractionDigits: 2 })}`;
    } catch (err) {
      console.error('Failed to load dashboard stats:', err);
    }
  },

  async loadAdminCustomers() {
    try {
      const customers = await API.getAllCustomers();
      this.state.adminCustomers = customers || [];
      this.renderAdminCustomers();
      this.renderBankDesk();
      this.renderAdminDashboardLists();
    } catch (err) {
      console.error(err);
    }
  },

  async loadAdminAccounts() {
    try {
      const accounts = await API.getAllAccountsAdmin();
      this.state.adminAccounts = accounts || [];
      this.renderAdminAccounts();
      this.renderBankDesk();
      this.renderAdminCharts();
    } catch (err) {
      console.error(err);
    }
  },

  async loadAdminLoans() {
    try {
      const pendingLoans = await API.getPendingLoansBank();
      this.state.adminLoans = pendingLoans || [];
      this.renderAdminLoans();
      this.renderAdminDashboardLists();
    } catch (err) {
      console.error(err);
    }
  },

  async loadAdminReports() {
    try {
      const txns = await API.getAdminReports();
      this.state.adminReports = txns || [];
      this.renderAdminReports();
      this.renderAdminCharts();
    } catch (err) {
      console.error(err);
    }
  },

  renderBankDesk() {
    const custBody = document.getElementById('bank-desk-cust-table-body');
    if (custBody) {
      if (this.state.adminCustomers.length === 0) {
        custBody.innerHTML = '<tr><td colspan="4" style="text-align: center; color: var(--text-muted); padding: 16px;">No customers onboarded yet.</td></tr>';
      } else {
        custBody.innerHTML = this.state.adminCustomers.map(c => `
          <tr>
            <td><code>${c.customerId}</code></td>
            <td>${c.firstName} ${c.lastName}</td>
            <td>${c.phone}</td>
            <td>
              <button class="btn btn-sm btn-outline" onclick="App.editCustomerBankDesk(${c.id})"><i class="fa-solid fa-pen"></i> Edit (Bank Desk)</button>
            </td>
          </tr>
        `).join('');
      }
    }

    const accBody = document.getElementById('bank-desk-acc-table-body');
    if (accBody) {
      if (this.state.adminAccounts.length === 0) {
        accBody.innerHTML = '<tr><td colspan="4" style="text-align: center; color: var(--text-muted); padding: 16px;">No accounts open.</td></tr>';
      } else {
        accBody.innerHTML = this.state.adminAccounts.map(a => `
          <tr>
            <td><code>${a.accountNumber}</code></td>
            <td><code>${a.customerId}</code></td>
            <td><span class="acc-type-chip">${a.accountType}</span></td>
            <td><strong style="color: var(--secondary);">$${(a.balance || 0).toFixed(2)}</strong></td>
          </tr>
        `).join('');
      }
    }
  },

  editCustomerBankDesk(custDbId) {
    const c = this.state.adminCustomers.find(item => item.id === custDbId);
    if (!c) return;
    document.getElementById('bankdesk-cust-id').value = c.id;
    document.getElementById('bankdesk-firstname').value = c.firstName || '';
    document.getElementById('bankdesk-lastname').value = c.lastName || '';
    document.getElementById('bankdesk-phone').value = c.phone || '';
    document.getElementById('bankdesk-email').value = c.user ? c.user.email : '';
    document.getElementById('bankdesk-address').value = c.address || '';
    this.openModal('modal-bank-desk-cust');
  },

  renderAdminCharts() {
    // 1. Account Status Donut Chart
    const accCanvas = document.getElementById('admin-account-chart');
    const accLegend = document.getElementById('account-chart-legend');
    if (accCanvas && accCanvas.getContext) {
      const ctx = accCanvas.getContext('2d');
      ctx.clearRect(0, 0, accCanvas.width, accCanvas.height);

      const accounts = this.state.adminAccounts || [];
      const statusCounts = {
        ACTIVE: accounts.filter(a => (a.status || 'ACTIVE') === 'ACTIVE').length,
        INACTIVE: accounts.filter(a => a.status === 'INACTIVE').length,
        FROZEN: accounts.filter(a => a.status === 'FROZEN').length
      };

      const total = (statusCounts.ACTIVE + statusCounts.INACTIVE + statusCounts.FROZEN) || 1;
      const data = [
        { label: 'Active', count: statusCounts.ACTIVE, color: '#10b981' },
        { label: 'Inactive', count: statusCounts.INACTIVE, color: '#f59e0b' },
        { label: 'Frozen', count: statusCounts.FROZEN, color: '#ef4444' }
      ];

      const centerX = accCanvas.width / 2;
      const centerY = accCanvas.height / 2;
      const radius = Math.min(centerX, centerY) - 10;
      const innerRadius = radius * 0.55;

      let startAngle = -Math.PI / 2;

      data.forEach(item => {
        const sliceAngle = (item.count / total) * 2 * Math.PI;
        if (sliceAngle > 0) {
          ctx.beginPath();
          ctx.arc(centerX, centerY, radius, startAngle, startAngle + sliceAngle);
          ctx.arc(centerX, centerY, innerRadius, startAngle + sliceAngle, startAngle, true);
          ctx.closePath();
          ctx.fillStyle = item.color;
          ctx.fill();
        }
        startAngle += sliceAngle;
      });

      if (accLegend) {
        accLegend.innerHTML = data.map(d => `
          <div class="chart-legend-item">
            <span class="chart-legend-dot" style="background:${d.color}"></span>
            <span>${d.label}: <strong>${d.count}</strong></span>
          </div>
        `).join('');
      }
    }

    // 2. Transaction Reports Bar Chart
    const repCanvas = document.getElementById('admin-reports-chart');
    const repLegend = document.getElementById('reports-chart-legend');
    if (repCanvas && repCanvas.getContext) {
      const ctx = repCanvas.getContext('2d');
      ctx.clearRect(0, 0, repCanvas.width, repCanvas.height);

      const txns = this.state.adminReports || [];
      const typeCounts = {
        DEPOSIT: txns.filter(t => t.transactionType === 'DEPOSIT').length,
        WITHDRAW: txns.filter(t => t.transactionType === 'WITHDRAW').length,
        TRANSFER: txns.filter(t => t.transactionType === 'TRANSFER').length
      };

      const bars = [
        { label: 'Deposits', count: typeCounts.DEPOSIT, color: '#10b981' },
        { label: 'Withdrawals', count: typeCounts.WITHDRAW, color: '#f59e0b' },
        { label: 'Transfers', count: typeCounts.TRANSFER, color: '#8b5cf6' }
      ];

      const maxCount = Math.max(...bars.map(b => b.count), 1);
      const paddingLeft = 30;
      const paddingBottom = 25;
      const chartWidth = repCanvas.width - paddingLeft - 20;
      const chartHeight = repCanvas.height - paddingBottom - 20;
      const barWidth = chartWidth / (bars.length * 2);

      bars.forEach((bar, index) => {
        const h = (bar.count / maxCount) * chartHeight;
        const x = paddingLeft + (index * 2 + 0.5) * barWidth;
        const y = repCanvas.height - paddingBottom - h;

        ctx.fillStyle = bar.color;
        ctx.fillRect(x, y, barWidth, Math.max(h, 2));

        // Draw value on top of bar
        ctx.fillStyle = '#94a3b8';
        ctx.font = '11px Inter, sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText(bar.count, x + barWidth / 2, y - 5);

        // Draw label
        ctx.fillText(bar.label, x + barWidth / 2, repCanvas.height - 8);
      });

      if (repLegend) {
        repLegend.innerHTML = bars.map(b => `
          <div class="chart-legend-item">
            <span class="chart-legend-dot" style="background:${b.color}"></span>
            <span>${b.label}: <strong>${b.count}</strong></span>
          </div>
        `).join('');
      }
    }
  },

  renderAdminDashboardLists() {
    // Pending loans table
    const pendingBody = document.getElementById('dash-pending-loans-body');
    const loans = this.state.adminLoans.slice(0, 5);
    if (loans.length === 0) {
      pendingBody.innerHTML = '<tr><td colspan="5" style="text-align: center; color: var(--text-muted); padding: 16px;">No pending loan applications.</td></tr>';
    } else {
      pendingBody.innerHTML = loans.map(l => `
        <tr>
          <td><code>${l.loanId || ('LOAN-' + l.id)}</code></td>
          <td><code>${l.customerId}</code></td>
          <td>${l.loanType}</td>
          <td><strong>$${l.amount.toLocaleString()}</strong></td>
          <td>
            <button class="btn btn-sm btn-secondary" onclick="App.approveLoan('${l.loanId}')">Approve</button>
            <button class="btn btn-sm btn-danger" onclick="App.rejectLoan('${l.loanId}')">Reject</button>
          </td>
        </tr>
      `).join('');
    }

    // Recent customers table
    const custBody = document.getElementById('dash-recent-cust-body');
    const recentCust = this.state.adminCustomers.slice(-5).reverse();
    if (recentCust.length === 0) {
      custBody.innerHTML = '<tr><td colspan="4" style="text-align: center; color: var(--text-muted); padding: 16px;">No registered customers.</td></tr>';
    } else {
      custBody.innerHTML = recentCust.map(c => `
        <tr>
          <td><code>${c.customerId}</code></td>
          <td>${c.firstName} ${c.lastName}</td>
          <td>${c.phone}</td>
          <td>${c.user ? c.user.username : '-'}</td>
        </tr>
      `).join('');
    }
  },

  renderAdminCustomers() {
    const tbody = document.getElementById('admin-cust-table-body');
    const query = document.getElementById('admin-cust-search').value.toLowerCase();

    const filtered = this.state.adminCustomers.filter(c => {
      return (c.customerId && c.customerId.toLowerCase().includes(query)) ||
        (`${c.firstName} ${c.lastName}`).toLowerCase().includes(query) ||
        (c.phone && c.phone.includes(query)) ||
        (c.user && c.user.username && c.user.username.toLowerCase().includes(query));
    });

    if (filtered.length === 0) {
      tbody.innerHTML = '<tr><td colspan="7" style="text-align: center; color: var(--text-muted); padding: 24px;">No matching customers found.</td></tr>';
      return;
    }

    tbody.innerHTML = filtered.map(c => `
      <tr>
        <td><strong style="font-family: monospace;">${c.customerId}</strong></td>
        <td>${c.firstName} ${c.lastName}</td>
        <td><code>${c.user ? c.user.username : '-'}</code></td>
        <td>${c.user ? c.user.email : '-'}</td>
        <td>${c.phone}</td>
        <td>${c.address}</td>
        <td>
          <button class="btn btn-sm btn-primary" onclick="App.inspectCustomerAdmin('${c.customerId}')"><i class="fa-solid fa-eye"></i> Audit</button>
          <button class="btn btn-sm btn-outline" onclick="App.editCustomerAdmin(${c.id})"><i class="fa-solid fa-pen"></i> Edit</button>
          <button class="btn btn-sm btn-danger" onclick="App.deleteCustomerAdmin(${c.id})"><i class="fa-solid fa-trash"></i> Delete</button>
        </td>
      </tr>
    `).join('');
  },

  async inspectCustomerAdmin(customerId) {
    try {
      let cust = this.state.adminCustomers.find(c => c.customerId === customerId);
      if (!cust) {
        cust = await API.getCustomerDetailsBank(customerId);
      }

      document.getElementById('inspect-full-name').textContent = cust ? `${cust.firstName} ${cust.lastName}` : customerId;
      document.getElementById('inspect-cust-id').textContent = `CID: ${customerId}`;
      document.getElementById('inspect-avatar-lg').textContent = cust && cust.firstName ? cust.firstName.charAt(0) : 'C';
      document.getElementById('inspect-email').textContent = cust && cust.user ? cust.user.email : '-';
      document.getElementById('inspect-phone').textContent = cust ? cust.phone : '-';
      document.getElementById('inspect-address').textContent = cust ? cust.address : '-';

      const [accountsRes, loansRes] = await Promise.allSettled([
        API.getAccountsByCustomerId(customerId),
        API.getLoansByCustomerId(customerId)
      ]);

      const accounts = accountsRes.status === 'fulfilled' ? accountsRes.value : [];
      const loans = loansRes.status === 'fulfilled' ? loansRes.value : [];

      const accList = document.getElementById('inspect-accounts-list');
      if (accounts.length === 0) {
        accList.innerHTML = '<p class="text-muted">No accounts open for this customer.</p>';
      } else {
        accList.innerHTML = accounts.map(a => `
          <div style="display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid var(--border-color);">
            <div><strong>${a.accountNumber}</strong> (${a.accountType})</div>
            <div><strong style="color: var(--secondary);">$${(a.balance || 0).toFixed(2)}</strong></div>
          </div>
        `).join('');
      }

      const loansList = document.getElementById('inspect-loans-list');
      if (loans.length === 0) {
        loansList.innerHTML = '<p class="text-muted">No loan history recorded.</p>';
      } else {
        loansList.innerHTML = loans.map(l => `
          <div style="display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid var(--border-color);">
            <div><strong>${l.loanType}</strong> - $${(l.amount || 0).toLocaleString()}</div>
            <div><span class="badge badge-${(l.status || 'PENDING').toLowerCase()}">${l.status}</span></div>
          </div>
        `).join('');
      }

      this.openModal('modal-inspect-customer');
    } catch (err) {
      this.showToast('Could not inspect customer file', 'error');
    }
  },

  renderAdminAccounts() {
    const tbody = document.getElementById('admin-acc-table-body');
    const query = document.getElementById('admin-acc-search').value.toLowerCase();

    const filtered = this.state.adminAccounts.filter(a => {
      return (a.accountNumber && a.accountNumber.toLowerCase().includes(query)) ||
        (a.customerId && a.customerId.toLowerCase().includes(query));
    });

    if (filtered.length === 0) {
      tbody.innerHTML = '<tr><td colspan="6" style="text-align: center; color: var(--text-muted); padding: 24px;">No matching accounts found.</td></tr>';
      return;
    }

    tbody.innerHTML = filtered.map(a => `
      <tr>
        <td><strong style="font-family: monospace;">${a.accountNumber}</strong></td>
        <td><code>${a.customerId}</code></td>
        <td><span class="acc-type-chip">${a.accountType}</span></td>
        <td><strong style="color: var(--secondary);">$${(a.balance || 0).toFixed(2)}</strong></td>
        <td><span class="badge badge-${(a.status || 'ACTIVE').toLowerCase()}">${a.status || 'ACTIVE'}</span></td>
        <td>
          <button class="btn btn-sm btn-outline" onclick="App.openAccountStatusModal('${a.accountNumber}', '${a.status || 'ACTIVE'}')"><i class="fa-solid fa-sliders"></i> Status</button>
          <button class="btn btn-sm btn-danger" onclick="App.closeAccount('${a.accountNumber}')">Close</button>
        </td>
      </tr>
    `).join('');
  },

  openAccountStatusModal(accountNumber, currentStatus) {
    document.getElementById('status-target-acc-num').value = accountNumber;
    document.getElementById('status-display-acc-num').value = accountNumber;
    document.getElementById('status-select').value = currentStatus || 'ACTIVE';
    this.openModal('modal-account-status');
  },

  renderAdminLoans() {
    const tbody = document.getElementById('admin-loans-table-body');
    if (this.state.adminLoans.length === 0) {
      tbody.innerHTML = '<tr><td colspan="8" style="text-align: center; color: var(--text-muted); padding: 24px;">No pending loan applications requiring review.</td></tr>';
      return;
    }

    tbody.innerHTML = this.state.adminLoans.map(l => `
      <tr>
        <td><strong style="font-family: monospace;">${l.loanId || ('LOAN-' + l.id)}</strong></td>
        <td><code>${l.customerId}</code></td>
        <td><span class="acc-type-chip">${l.loanType}</span></td>
        <td><strong>$${l.amount.toLocaleString()}</strong></td>
        <td>${l.durationMonths} Months</td>
        <td>${l.appliedDate ? new Date(l.appliedDate).toLocaleDateString() : '-'}</td>
        <td><span class="badge badge-pending">PENDING</span></td>
        <td>
          <button class="btn btn-sm btn-secondary" onclick="App.approveLoan('${l.loanId}')"><i class="fa-solid fa-check"></i> Approve</button>
          <button class="btn btn-sm btn-danger" onclick="App.rejectLoan('${l.loanId}')"><i class="fa-solid fa-xmark"></i> Reject</button>
        </td>
      </tr>
    `).join('');
  },

  renderAdminReports() {
    const tbody = document.getElementById('admin-reports-table-body');
    const query = document.getElementById('admin-reports-search').value.toLowerCase();

    const filtered = this.state.adminReports.filter(t => {
      return (t.transactionId && t.transactionId.toLowerCase().includes(query)) ||
        (t.sourceAccountNumber && t.sourceAccountNumber.toLowerCase().includes(query)) ||
        (t.description && t.description.toLowerCase().includes(query));
    });

    if (filtered.length === 0) {
      tbody.innerHTML = '<tr><td colspan="7" style="text-align: center; color: var(--text-muted); padding: 24px;">No transaction logs match search query.</td></tr>';
      return;
    }

    tbody.innerHTML = filtered.map(t => `
      <tr>
        <td><code>${t.transactionId || ('TXN-' + t.id)}</code></td>
        <td>${t.timestamp ? new Date(t.timestamp).toLocaleString() : '-'}</td>
        <td><span class="badge-${t.transactionType.toLowerCase()}">${t.transactionType}</span></td>
        <td><code>${t.sourceAccountNumber}</code></td>
        <td><code>${t.destinationAccountNumber || '-'}</code></td>
        <td><strong>$${t.amount.toFixed(2)}</strong></td>
        <td>${t.description}</td>
      </tr>
    `).join('');
  },

  /* Admin Action Helpers */
  async approveLoan(loanId) {
    try {
      await API.approveLoanAdmin(loanId);
      this.showToast(`Loan ${loanId} approved successfully!`, 'success');
      this.loadAdminData();
    } catch (err) {
      this.showToast(err.message, 'error');
    }
  },

  async rejectLoan(loanId) {
    try {
      await API.rejectLoanAdmin(loanId);
      this.showToast(`Loan ${loanId} rejected.`, 'info');
      this.loadAdminData();
    } catch (err) {
      this.showToast(err.message, 'error');
    }
  },

  async changeStatus(accountNumber, newStatus) {
    if (!newStatus) return;
    try {
      await API.changeAccountStatus(accountNumber, newStatus);
      this.showToast(`Account ${accountNumber} status changed to ${newStatus}`, 'success');
      this.loadAdminAccounts();
    } catch (err) {
      this.showToast(err.message, 'error');
    }
  },

  async closeAccount(accountNumber) {
    if (!confirm(`Are you sure you want to close account ${accountNumber}?`)) return;
    try {
      await API.closeAccountAdmin(accountNumber);
      this.showToast(`Account ${accountNumber} closed.`, 'warning');
      this.loadAdminAccounts();
    } catch (err) {
      this.showToast(err.message, 'error');
    }
  },

  editCustomerAdmin(custDbId) {
    const c = this.state.adminCustomers.find(item => item.id === custDbId);
    if (!c) return;
    document.getElementById('edit-cust-db-id').value = c.id;
    document.getElementById('edit-cust-cid').value = c.customerId;
    document.getElementById('edit-firstname').value = c.firstName || '';
    document.getElementById('edit-lastname').value = c.lastName || '';
    document.getElementById('edit-phone').value = c.phone || '';
    document.getElementById('edit-address').value = c.address || '';
    this.openModal('modal-edit-customer');
  },

  async deleteCustomerAdmin(custDbId) {
    if (!confirm('Are you sure you want to delete this customer?')) return;
    try {
      await API.deleteCustomerAdmin(custDbId);
      this.showToast('Customer deleted successfully', 'info');
      this.loadAdminCustomers();
    } catch (err) {
      this.showToast(err.message, 'error');
    }
  },

  exportReportsCSV() {
    if (this.state.adminReports.length === 0) {
      this.showToast('No report data to export', 'warning');
      return;
    }

    const headers = ['Transaction ID', 'Timestamp', 'Type', 'Source Account', 'Destination Account', 'Amount', 'Description'];
    const rows = this.state.adminReports.map(t => [
      t.transactionId || ('TXN-' + t.id),
      t.timestamp ? new Date(t.timestamp).toLocaleString() : '',
      t.transactionType,
      t.sourceAccountNumber,
      t.destinationAccountNumber || '',
      t.amount,
      `"${(t.description || '').replace(/"/g, '""')}"`
    ]);

    const csvContent = 'data:text/csv;charset=utf-8,' + [headers.join(','), ...rows.map(r => r.join(','))].join('\n');
    const encodedUri = encodeURI(csvContent);
    const link = document.createElement('a');
    link.setAttribute('href', encodedUri);
    link.setAttribute('download', `Bank_Transactions_Report_${new Date().toISOString().slice(0, 10)}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);

    this.showToast('Global transaction report exported as CSV!', 'success');
  }
};

window.App = App;

const fs = require('fs');
const path = require('path');

/**
 * Reads OrangeHRM credentials and base URL from environment variables,
 * falling back to the public demo credentials for ease of execution.
 */
function getCredentials() {
  return {
    baseUrl: process.env.ORANGEHRM_URL || 'https://opensource-demo.orangehrmlive.com/',
    username: process.env.ORANGEHRM_USERNAME || 'Admin',
    password: process.env.ORANGEHRM_PASSWORD || 'admin123',
  };
}

/**
 * Logs into OrangeHRM using the provided page and credentials.
 * Uses explicit locator waits without hardcoded sleeps.
 * @param {import('@playwright/test').Page} page
 */
async function loginAsAdmin(page) {
  const { baseUrl, username, password } = getCredentials();

  await page.goto(baseUrl, { waitUntil: 'domcontentloaded' });

  const usernameInput = page.locator('input[name="username"]');
  const passwordInput = page.locator('input[name="password"]');
  const loginButton = page.getByRole('button', { name: 'Login' });

  await usernameInput.waitFor({ state: 'visible', timeout: 20000 });
  await usernameInput.fill(username);
  await passwordInput.fill(password);
  await loginButton.click();

  await page.waitForURL('**/dashboard/**', { timeout: 25000 });
}

/**
 * Waits for the OrangeHRM loading spinner to disappear if present.
 * @param {import('@playwright/test').Page} page
 */
async function waitForSpinnerToDisappear(page) {
  const spinner = page.locator('.oxd-loading-spinner');
  // Wait briefly to see if spinner appears, then wait until it detaches
  await spinner.first().waitFor({ state: 'detached', timeout: 20000 }).catch(() => {});
}

/**
 * Saves an execution evidence screenshot into the screenshots/ directory.
 * @param {import('@playwright/test').Page} page
 * @param {string} filenameWithoutExt
 */
async function captureEvidence(page, filenameWithoutExt) {
  const dir = path.resolve(__dirname, '..', 'screenshots');
  if (!fs.existsSync(dir)) {
    fs.mkdirSync(dir, { recursive: true });
  }
  const safeName = filenameWithoutExt.replace(/[^a-zA-Z0-9_-]/g, '_');
  const filePath = path.join(dir, `${safeName}.png`);
  await page.screenshot({ path: filePath, fullPage: false });
  return filePath;
}

module.exports = {
  getCredentials,
  loginAsAdmin,
  waitForSpinnerToDisappear,
  captureEvidence,
};


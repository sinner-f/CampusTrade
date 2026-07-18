import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

const requiredFiles = [
  '.env.example',
  'docker-compose.yml',
  'frontend/.env.production',
  'nginx/campus-trade.conf',
  'scripts/init-database.sql',
  'scripts/reset-demo-database.sql',
  'scripts/smoke-test.ps1',
  'scripts/smoke-test.sh',
  'scripts/start-all.bat',
  'scripts/start-all.sh',
  'scripts/stop-all.bat',
  'scripts/stop-all.sh',
  'docs/部署说明.md',
  'docs/演示脚本.md',
  'docs/接口烟测清单.md',
  'README.md',
];

const checks = [];

function read(relativePath) {
  const absolutePath = path.join(root, relativePath);
  if (!fs.existsSync(absolutePath)) {
    throw new Error(`Missing required file: ${relativePath}`);
  }
  return fs.readFileSync(absolutePath, 'utf8');
}

function expectFile(relativePath) {
  checks.push(() => read(relativePath));
}

function expectContains(relativePath, patterns) {
  checks.push(() => {
    const text = read(relativePath);
    for (const pattern of patterns) {
      if (!pattern.test(text)) {
        throw new Error(`${relativePath} is missing ${pattern}`);
      }
    }
  });
}

function expectCondition(description, fn) {
  checks.push(() => {
    if (!fn()) {
      throw new Error(description);
    }
  });
}

function expectJpeg(relativePath) {
  expectCondition(`${relativePath} must be a real JPEG file`, () => {
    const data = fs.readFileSync(path.join(root, relativePath));
    return data.length > 4 && data[0] === 0xff && data[1] === 0xd8 && data[2] === 0xff;
  });
}

function expectNotContains(relativePath, patterns) {
  checks.push(() => {
    const text = read(relativePath);
    for (const pattern of patterns) {
      if (pattern.test(text)) {
        throw new Error(`${relativePath} must not contain ${pattern}`);
      }
    }
  });
}

for (const file of requiredFiles) {
  expectFile(file);
}

expectContains('.env.example', [
  /MYSQL_HOST=/,
  /MYSQL_PORT=/,
  /MYSQL_DATABASE=/,
  /MYSQL_USER=/,
  /MYSQL_PASSWORD=/,
  /JWT_SECRET=/,
  /INTERNAL_TOKEN=/,
  /UPLOAD_ROOT=/,
  /DEEPSEEK_API_KEY=/,
  /AI_FAKE_MODE=/,
]);
expectCondition('.env.example demo secrets must satisfy SecuritySecretValidator length rules', () => {
  const values = Object.fromEntries(read('.env.example')
    .split(/\r?\n/)
    .filter((line) => line.includes('=') && !line.trim().startsWith('#'))
    .map((line) => line.split(/=(.*)/s).slice(0, 2)));
  return values.JWT_SECRET?.trim().length >= 32
    && values.INTERNAL_TOKEN?.trim().length >= 32
    && values.JWT_SECRET?.trim() !== 'local-jwt-secret-local-jwt-secret-local-jwt-secret'
    && values.INTERNAL_TOKEN?.trim() !== 'local-internal-secret';
});
expectNotContains('.env.example', [/replace-with-at-least-16-characters/]);

expectContains('scripts/start-all.bat', [/java/i, /mvn/i, /pnpm/i, /mysql/i, /logs\\pids\.txt|logs\/pids\.txt/i, /api-gateway/i]);
expectContains('scripts/start-all.sh', [/java/i, /mvn/i, /pnpm/i, /mysql/i, /logs\/pids\.txt/i, /api-gateway/i]);
expectContains('scripts/stop-all.bat', [/logs\\pids\.txt|logs\/pids\.txt/i, /taskkill/i]);
expectContains('scripts/stop-all.sh', [/logs\/pids\.txt/i, /kill/]);

expectNotContains('scripts/init-database.sql', [/DROP\s+DATABASE/i, /DROP\s+TABLE/i]);
expectContains('scripts/init-database.sql', [/SOURCE\s+sql\/01_create_database\.sql/i, /SOURCE\s+sql\/03_insert_mock_data\.sql/i]);
expectContains('scripts/reset-demo-database.sql', [/DANGER|危险/i, /DROP\s+DATABASE/i, /SOURCE\s+sql\/01_create_database\.sql/i]);

expectContains('docker-compose.yml', [/mysql:8/i, /redis:/i, /3306:3306/, /6379:6379/]);
expectNotContains('docker-compose.yml', [/api-gateway/i, /auth-service/i, /frontend/i]);

expectContains('nginx/campus-trade.conf', [
  /root\s+.*frontend\/dist/i,
  /try_files\s+\$uri\s+\$uri\/\s+\/index\.html/i,
  /location\s+\/api\//i,
  /proxy_pass\s+http:\/\/127\.0\.0\.1:8080\/api\//i,
  /location\s+\/uploads\//i,
  /alias\s+.*uploads/i,
  /client_max_body_size\s+(8|[1-9][0-9]+)m/i,
]);

expectContains('scripts/smoke-test.ps1', [/buyer@example\.com/, /admin@example\.com/, /auth\/login/, /categories/, /products/, /favorites/, /conversations/, /orders/, /reports/, /admin\/products/, /admin\/reports/]);
expectContains('scripts/smoke-test.sh', [/buyer@example\.com/, /admin@example\.com/, /auth\/login/, /categories/, /products/, /favorites/, /conversations/, /orders/, /reports/, /admin\/products/, /admin\/reports/]);
expectContains('scripts/smoke-test.ps1', [/14 create order/, /17 seller complete order/, /20 handle report/, /demo-product-1\.jpg/]);
expectContains('scripts/smoke-test.sh', [/14 create order/, /17 seller complete order/, /20 handle report/, /demo-product-1\.jpg/]);
expectNotContains('scripts/smoke-test.ps1', [/15 handle report/, /demo-product-1\.svg/]);
expectNotContains('scripts/smoke-test.sh', [/15 handle report/, /demo-product-1\.svg/]);
expectJpeg('uploads/products/2026/06/demo-product-1.jpg');
expectJpeg('uploads/products/2026/06/demo-product-2.jpg');
expectContains('sql/03_insert_mock_data.sql', [/demo-product-1\.jpg/, /demo-product-2\.jpg/, /image\/jpeg/]);
expectNotContains('sql/03_insert_mock_data.sql', [/demo-product-1\.svg/, /demo-product-2\.svg/]);

expectContains('docs/部署说明.md', [/Windows/, /Linux|macOS/, /Nginx/, /AI_FAKE_MODE/, /reset-demo-database\.sql/, /端口冲突/]);
expectContains('docs/演示脚本.md', [/admin@example\.com/, /seller@example\.com/, /buyer@example\.com/, /AI_FAKE_MODE/, /reset-demo-database\.sql/, /\/admin/]);
expectContains('docs/接口烟测清单.md', [/登录 buyer/, /获取当前用户/, /查询分类/, /发布商品/, /收藏商品/, /创建会话/, /发送消息/, /创建订单/, /卖家接受订单/, /卖家完成订单/, /提交举报/, /登录 admin/, /查询待审核商品/, /查询举报/, /处理举报/]);
expectContains('docs/接口烟测清单.md', [/\| 20 \| 处理举报 \|/, /demo-product-1\.jpg/]);
expectContains('README.md', [/scripts\/start-all/, /scripts\/smoke-test/, /nginx\/campus-trade\.conf/, /演示账号|Demo Accounts/]);

for (const check of checks) {
  check();
}

console.log(`Phase 6 static verification passed (${checks.length} checks).`);

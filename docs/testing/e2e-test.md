# E2E 测试 (Playwright)

## 1. 核心用户流程

```
流程 1: 浏览电影 → 选择场次 → 选座 → 下单 → 支付 → 出票 → 验票
流程 2: 注册 → 登录 → 收藏电影 → 查看订单
流程 3: 管理端 → 登录 → 创建影院 → 创建影厅 → 排片 → 发布
```

## 2. Playwright 示例

```typescript
import { test, expect } from '@playwright/test';

test('完整购票流程', async ({ page }) => {
    await page.goto('/movies');
    await page.click('text=你好，李焕英');
    await page.click('text=1号厅');
    await page.click('text=A1');
    await page.click('button=确认选座');
    await page.click('button=立即支付');
    await expect(page.locator('.order-success')).toBeVisible();
});
```

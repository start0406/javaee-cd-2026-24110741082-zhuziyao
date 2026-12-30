package com.campus.service;

import com.campus.dao.GoodsDao;
import com.campus.entity.Goods;
import com.campus.exception.BizException;
import java.util.List;

// 商品业务层：把"规则"集中在 Servlet 与 DAO 之间，Servlet 不再自己写 if 判断
public class GoodsService {

    // ------------------------------------------------------------------
    // 商品审核状态常量（与 db/init.sql 字典一致，避免各处散落魔数）
    // ------------------------------------------------------------------
    /** 待审核：新增商品的初始状态，唯一可进入审核流程的状态 */
    public static final int STATUS_PENDING  = 0;
    /** 已通过（已上架）：审核通过后的可售状态 */
    public static final int STATUS_APPROVED = 1;
    /** 已驳回：审核不通过，须先修改商品内容并重新提交后才能再次审核 */
    public static final int STATUS_REJECTED = 2;
    /** 已下架：举报核实后联动下架 */
    public static final int STATUS_OFFLINE  = 3;
    /** 已删除：管理员主动下架（软删除，见缺陷 D-01） */
    public static final int STATUS_DELETED  = 4;

    private static final int TITLE_MAX = 120;
    private final GoodsDao dao = new GoodsDao();

    public List<Goods> listAll() {
        return dao.findAll();
    }

    // 新增：校验后写入，状态由服务端固定为 PENDING（待审核）
    public void add(Goods g) {
        validate(g);
        g.setStatus(STATUS_PENDING);
        int rows = dao.insert(g);
        if (rows != 1) {
            throw new BizException("新增失败，请稍后重试");
        }
    }

    // 编辑：校验后保存，不允许通过编辑直接改审核状态
    // 例外：已驳回(REJECTED)商品修改内容后自动回到 PENDING，
    //       即"禁止 REJECTED 直接 -> APPROVED，须先修改商品内容"的闭环入口
    public void update(Goods g) {
        validate(g);
        Goods old = dao.findById(g.getId());
        if (old == null) {
            throw new BizException("要修改的商品不存在或已被删除");
        }
        int rows = (old.getStatus() == STATUS_REJECTED)
                ? dao.updateAndResubmit(g)
                : dao.update(g);
        if (rows != 1) {
            throw new BizException("要修改的商品不存在或已被删除");
        }
    }

    // 审核入口（兼容旧调用名）：委托给状态机 auditGoods
    public void audit(int id, int status, String reason) {
        auditGoods(id, status, reason);
    }

    // ------------------------------------------------------------------
    // 商品审核状态机：集中定义合法状态转换，禁止非法流转
    //   PENDING  -> APPROVED / REJECTED   （允许）
    //   REJECTED -> APPROVED              （禁止：须先修改商品内容回到 PENDING）
    //   APPROVED / OFFLINE / DELETED      （不可再次审核）
    // ------------------------------------------------------------------
    public void auditGoods(int id, int targetStatus, String reason) {
        if (targetStatus != STATUS_APPROVED && targetStatus != STATUS_REJECTED) {
            throw new BizException("审核状态只能是 1(通过) 或 2(驳回)");
        }
        Goods g = dao.findById(id);
        if (g == null) {
            throw new BizException("商品不存在");
        }
        int current = g.getStatus();
        if (!canTransition(current, targetStatus)) {
            // 对最易混淆的 REJECTED -> APPROVED 给出明确可操作的提示
            if (current == STATUS_REJECTED && targetStatus == STATUS_APPROVED) {
                throw new BizException("已驳回商品不能直接审核通过，须先修改商品内容并重新提交审核");
            }
            throw new BizException("该商品当前状态为「" + statusText(current) + "」，不能重复审核");
        }
        String r = (reason == null || reason.trim().isEmpty())
                ? (targetStatus == STATUS_APPROVED ? "审核通过" : "商品信息不符合平台规定")
                : reason.trim();
        dao.audit(id, targetStatus, r);
    }

    /** 状态转换规则表：仅待审核(PENDING)可被审核为通过/驳回 */
    public static boolean canTransition(int from, int to) {
        return from == STATUS_PENDING
                && (to == STATUS_APPROVED || to == STATUS_REJECTED);
    }

    // 下架：软删除（status=STATUS_DELETED），只允许对 PENDING/APPROVED 状态的商品操作
    public void offline(int id) {
        Goods g = dao.findById(id);
        if (g == null) {
            throw new BizException("商品不存在");
        }
        if (g.getStatus() == STATUS_OFFLINE || g.getStatus() == STATUS_DELETED) {
            throw new BizException("该商品已下架，无需重复操作");
        }
        int rows = dao.delete(id);   // DAO 内部：UPDATE status=4 WHERE id=? AND status IN (0,1)
        if (rows != 1) {
            throw new BizException("下架失败，状态已变更，请刷新后重试");
        }
    }

    private void validate(Goods g) {
        if (g.getTitle() == null || g.getTitle().trim().isEmpty()) {
            throw new BizException("商品标题不能为空");
        }
        if (g.getTitle().trim().length() > TITLE_MAX) {
            throw new BizException("商品标题不能超过 " + TITLE_MAX + " 个字");
        }
        if (g.getPrice() < 0) {
            throw new BizException("价格不能为负数");
        }
        if (g.getSellerName() == null || g.getSellerName().trim().isEmpty()) {
            throw new BizException("卖家名称不能为空");
        }
        g.setTitle(g.getTitle().trim());
        g.setSellerName(g.getSellerName().trim());
        if (g.getDescription() == null) {
            g.setDescription("");
        }
        if (g.getImage() == null) {
            g.setImage("");
        }
        if (g.getCategory() == null || g.getCategory().trim().isEmpty()) {
            g.setCategory("其他");
        }
    }

    public static String statusText(int status) {
        switch (status) {
            case STATUS_PENDING:  return "待审核";
            case STATUS_APPROVED: return "已通过";
            case STATUS_REJECTED: return "已驳回";
            case STATUS_OFFLINE:  return "已下架";
            case STATUS_DELETED:  return "已删除";
            default: return String.valueOf(status);
        }
    }
}

package com.hp.netherificbugfix.helper;

/**
 * 供能力提供者混入实现的安全失效接口，便于在 AttachCapabilitiesEvent 中登记失效监听。
 */
public interface InvalidateableCapabilityProvider {
    /**
     * 使能力实例对应的 LazyOptional 失效，防止实体卸载或移除后残留引用。
     */
    void netherificbugfix$invalidate();
}

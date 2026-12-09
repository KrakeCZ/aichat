#ifndef HTP_COMPAT_H
#define HTP_COMPAT_H

#include "ggml.h"

// Compatibility shims for ggml-hexagon 2.0 against our local ggml.h
// (avoids modifying core ggml/llama.cpp headers and keeps PrismML/Ternary-Bonsai/MTP intact)

#ifndef GGML_TYPE_F8_E4M3
#define GGML_HEXAGON_NO_F8_E4M3 1
#define GGML_TYPE_F8_E4M3 ((enum ggml_type) 250)
#endif

#ifndef GGML_OP_TOP_K_MASK
#define GGML_OP_TOP_K_MASK ((enum ggml_op) 126)
#endif

static inline const struct ggml_tensor * ggml_get_src_scale(const struct ggml_tensor * t, int idx) {
    GGML_UNUSED(t);
    GGML_UNUSED(idx);
    return NULL;
}

static inline bool ggml_needs_scale(enum ggml_type type) {
    GGML_UNUSED(type);
    return false;
}

static inline enum ggml_prec ggml_prec_get_acc(const struct ggml_tensor * a) {
    if (!a) {
        return GGML_PREC_DEFAULT;
    }
    if (a->op == GGML_OP_FLASH_ATTN_EXT) {
        return (enum ggml_prec) a->op_params[3];
    }
    if (a->op == GGML_OP_MUL_MAT || a->op == GGML_OP_MUL_MAT_ID) {
        return (enum ggml_prec) a->op_params[0];
    }
    return GGML_PREC_DEFAULT;
}

static inline enum ggml_prec ggml_prec_get_src(const struct ggml_tensor * a, int idx) {
    if (!a || idx != 1) {
        return GGML_PREC_DEFAULT;
    }
    if (a->op == GGML_OP_MUL_MAT || a->op == GGML_OP_MUL_MAT_ID) {
        return (enum ggml_prec) a->op_params[2 + idx];
    }
    return GGML_PREC_DEFAULT;
}

static inline bool ggml_flash_attn_ext_has_bias(const struct ggml_tensor * t) {
    GGML_UNUSED(t);
    return false;
}

static inline bool ggml_rope_get_truncate(const struct ggml_tensor * t) {
    GGML_UNUSED(t);
    // Local ggml.c always truncates RoPE frequencies (pre-ggml_rope_set_truncate API)
    return true;
}

#endif // HTP_COMPAT_H

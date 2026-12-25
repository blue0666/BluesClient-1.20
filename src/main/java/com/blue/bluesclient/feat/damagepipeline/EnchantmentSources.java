package com.blue.bluesclient.feat.damagepipeline;

import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.objectweb.asm.Opcodes.*;

/**
 * JLME 先读完全部等级，再分支提交数值。加载时追踪每个数值实际使用的等级，
 * 不依赖附魔 ID、局部变量名或提交顺序。运行时只记录原调用的参数和结果。
 */
public final class EnchantmentSources extends SourceInterpreter {
    private EnchantmentSources() { super(ASM9); }

    private static boolean levelRead(AbstractInsnNode insn) {
        return insn instanceof MethodInsnNode call && call.getOpcode() == INVOKEVIRTUAL
                && call.name.equals("getEnchantmentLevel") && call.desc.endsWith("/Enchantment;)I")
                && Type.getArgumentTypes(call.desc).length == 1;
    }

    @Override
    public SourceValue copyOperation(AbstractInsnNode insn, SourceValue value) {
        return value;
    }

    @Override
    public SourceValue unaryOperation(AbstractInsnNode insn, SourceValue value) {
        return switch (insn.getOpcode()) {
            case I2F, F2I, INEG, FNEG -> value;
            default -> super.unaryOperation(insn, value);
        };
    }

    @Override
    public SourceValue binaryOperation(AbstractInsnNode insn, SourceValue a, SourceValue b) {
        return switch (insn.getOpcode()) {
            case IADD, ISUB, IMUL, IDIV, FADD, FSUB, FMUL, FDIV -> merge(a, b);
            default -> super.binaryOperation(insn, a, b);
        };
    }

    @Override
    public SourceValue naryOperation(AbstractInsnNode insn, List<? extends SourceValue> args) {
        if (insn instanceof MethodInsnNode call && call.owner.equals("java/lang/Math")
                && (call.name.equals("min") || call.name.equals("max")) && call.desc.equals("(FF)F")) {
            return merge(args.get(0), args.get(1));
        }
        return super.naryOperation(insn, args);
    }

    public static void link(ClassNode owner) {
        for (MethodNode method : owner.methods) {
            if (!method.desc.startsWith("(Lnet/minecraftforge/event/entity/living/Living")) continue;
            try {
                link(owner.name, method, new Analyzer<>(new EnchantmentSources()).analyze(owner.name, method));
            } catch (AnalyzerException ignored) {
                // 其他版本的处理器无法分析时，保留 Forge 监听器名称。
            }
        }
    }

    private static void link(String owner, MethodNode method, Frame<SourceValue>[] frames) {
        AbstractInsnNode[] code = method.instructions.toArray();
        Map<AbstractInsnNode, Integer> reads = new HashMap<>();
        for (int i = 0; i < code.length; i++) {
            if (!(code[i] instanceof MethodInsnNode call) || frames[i] == null
                    || call.getOpcode() != INVOKEVIRTUAL || !call.desc.equals("(F)V")) continue;
            boolean event = call.name.equals("setAmount") && call.owner.startsWith("net/minecraftforge/event/entity/living/");
            boolean bonus = call.owner.equals("com/kettle/pml/core/DamageControl")
                    && (call.name.endsWith("Bonus") || call.name.endsWith("SpecialReduction") || call.name.equals("SetWeaponDamage"));
            if (!event && !bonus) continue;

            SourceValue amount = frames[i].getStack(frames[i].getStackSize() - 1);
            var sources = amount.insns.stream().filter(EnchantmentSources::levelRead).toList();
            if (!event && sources.size() != 1) continue;
            int key = sources.size() == 1 ? reads.computeIfAbsent(sources.get(0), n -> reads.size()) : -1;

            // 复制 (接收者, 数值)。PML 在提交前标记名称，事件在写入后读取真实结果。
            method.instructions.insertBefore(call, new InsnNode(DUP2));
            InsnList hook = new InsnList();
            hook.add(new InsnNode(POP));
            hook.add(new LdcInsnNode(key));
            hook.add(new MethodInsnNode(INVOKESTATIC, owner, "bluesclient$source", "(Ljava/lang/Object;I)V"));
            if (event) method.instructions.insert(call, hook);
            else method.instructions.insertBefore(call, hook);
        }
        reads.forEach((read, key) -> {
            // (物品, 附魔) -> (附魔, 物品, 附魔) -> (附魔, 等级) -> 原等级
            method.instructions.insertBefore(read, new InsnNode(DUP_X1));
            InsnList hook = new InsnList();
            hook.add(new LdcInsnNode(key));
            hook.add(new MethodInsnNode(INVOKESTATIC, owner, "bluesclient$level", "(Ljava/lang/Object;II)I"));
            method.instructions.insert(read, hook);
        });
        method.maxStack += 2;
    }
}

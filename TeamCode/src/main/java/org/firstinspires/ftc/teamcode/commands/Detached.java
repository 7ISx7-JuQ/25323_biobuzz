package org.firstinspires.ftc.teamcode.commands;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.EndCondition;

/**
 * 묶음(sequential 등) 안에서 명령을 따로 실행하고 끝날 때까지 기다린다.
 *
 * 묶음은 안에 든 모든 명령의 Mechanism 을 처음부터 끝까지 붙잡아서, 그냥 넣으면 오토 내내
 * 블로커·쐐기의 기본 명령이 멈춘다. 이렇게 감싸면 실제로 실행되는 동안만 붙잡는다.
 *
 * ivy 1.1.1 의 {@code Command.proxy()} 는 완료 조건이 거꾸로라 시작하자마자 끝나므로 쓰지 않는다.
 */
public final class Detached {
    private Detached() { }

    public static Command detached(Command command) {
        return Command.build()
                .setStart(command::schedule)
                .setDone(() -> !command.isScheduled())
                .setEnd(condition -> {
                    if (condition != EndCondition.NATURALLY && command.isScheduled()) command.cancel();
                });
    }
}

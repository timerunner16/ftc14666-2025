package org.firstinspires.ftc.teamcode.commands.channel;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.subsystems.Channel;


public class ChannelSpinDown extends Command {
    private Channel m_channel;
    
    public ChannelSpinDown() {
        super("ChannelSpinDown");
        m_channel = Channel.getInstance();
        addRequirements(m_channel);
    }
    
    @Override
    public void execute() {
        m_channel.channelOut();
    }
    
    @Override
    public void end(boolean interrupted) {
        m_channel.channelStop();
    }
}

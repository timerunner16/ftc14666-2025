package org.firstinspires.ftc.teamcode.commands.channel;

import org.firstinspires.ftc.teamcode.Command;
import org.firstinspires.ftc.teamcode.subsystems.Channel;


public class ChannelSpinUp extends Command {
    private Channel m_channel;
    
    public ChannelSpinUp() {
        super("ChannelSpinUp");
        m_channel = Channel.getInstance();
        addRequirements(m_channel);
    }
    
    @Override
    public void execute() {
        m_channel.channelIn();
    }
    
    @Override
    public void end(boolean interrupted) {
        m_channel.channelStop();
    }
}
